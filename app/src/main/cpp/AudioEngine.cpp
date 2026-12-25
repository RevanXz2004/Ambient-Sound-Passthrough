#include "AudioEngine.h"
#include <algorithm>
#include <cmath>
#include <sstream>
#include <iomanip>

using namespace oboe;

static float safe(float x) { return std::isfinite(x) ? std::max(-1.f, std::min(1.f, x)) : 0.f; }

Result AudioEngine::openInput(int channels, int rate, int deviceId, SharingMode sharing) {
    AudioStreamBuilder b;
    b.setDirection(Direction::Input)->setPerformanceMode(PerformanceMode::LowLatency)
        ->setSharingMode(sharing)->setFormat(AudioFormat::Float)
        ->setFormatConversionAllowed(true)->setChannelCount(channels)->setSampleRate(rate)
        ->setSampleRateConversionQuality(SampleRateConversionQuality::Medium)
        ->setInputPreset(InputPreset::VoiceRecognition)
        ->setDataCallback(this)->setErrorCallback(this);
    if (deviceId >= 0) b.setDeviceId(deviceId);
    Result result = b.openStream(in_);
    if (result != Result::OK && in_) {
        in_->close();
        in_.reset();
    }
    return result;
}

std::string AudioEngine::start(int inputDeviceId) {
    if (running_) return "";
    AudioStreamBuilder b;
    b.setDirection(Direction::Output)->setPerformanceMode(PerformanceMode::LowLatency)
        ->setSharingMode(SharingMode::Exclusive)->setFormat(AudioFormat::Float)
        ->setFormatConversionAllowed(true)->setChannelCount(2)->setUsage(Usage::Media)
        ->setDataCallback(this)->setErrorCallback(this);
    Result r = b.openStream(out_);
    if (r != Result::OK) { stop(); return std::string("Output gagal: ") + convertToText(r); }

    requestedInputDeviceId_ = inputDeviceId;
    // Fallback dibatasi: pertahankan device ID yang dipilih; hanya konfigurasi kanal
    // dan sharing mode yang boleh berubah. -1 berarti Android memilih input default.
    r = openInput(2, out_->getSampleRate(), inputDeviceId, SharingMode::Exclusive);
    if (r != Result::OK) r = openInput(2, out_->getSampleRate(), inputDeviceId, SharingMode::Shared);
    if (r != Result::OK) r = openInput(1, out_->getSampleRate(), inputDeviceId, SharingMode::Exclusive);
    if (r != Result::OK) r = openInput(1, out_->getSampleRate(), inputDeviceId, SharingMode::Shared);
    if (r != Result::OK) {
        stop();
        return std::string("Input gagal untuk device id ") +
            std::to_string(inputDeviceId) + ": " + convertToText(r);
    }

    inChannels_ = in_->getChannelCount();
    outChannels_ = out_->getChannelCount();
    burst_ = std::max(out_->getFramesPerBurst(), 64);
    if (in_->getSampleRate() != out_->getSampleRate()) { stop(); return "Sample rate tidak cocok"; }
    out_->setBufferSizeInFrames(burst_ * 2);

    ring_.reset();
    underruns_ = 0; overflows_ = 0; skips_ = 0;
    peakL_ = 0.f; peakR_ = 0.f;
    smoothGain_ = 0.f;  // fade-in aman saat start
    limiterGain_ = 1.f;
    primed_ = false;
    failed_ = false;
    r = in_->requestStart();
    if (r == Result::OK) r = out_->requestStart();
    if (r != Result::OK) { stop(); return std::string("Start gagal: ") + convertToText(r); }
    running_ = true;
    return "";
}

void AudioEngine::stop() {
    running_ = false;
    // stop() + close() menunggu callback selesai sebelum resource dilepas
    for (auto *s : {&in_, &out_}) {
        if (*s) { (*s)->stop(); (*s)->close(); s->reset(); }
    }
}

DataCallbackResult AudioEngine::onAudioReady(AudioStream *s, void *data, int32_t n) {
    auto *x = static_cast<float *>(data);
    const int ch = s->getChannelCount();
    if (s->getDirection() == Direction::Input) {
        float pl = 0.f, pr = 0.f;
        for (int i = 0; i < n; ++i) {
            const float l = safe(x[i * ch]);
            const float r = ch > 1 ? safe(x[i * ch + 1]) : l;  // mono -> dual mono
            pl = std::max(pl, std::fabs(l));
            pr = std::max(pr, std::fabs(r));
            if (!ring_.push({l, r})) ++overflows_;
        }
        peakL_ = pl; peakR_ = pr;
        return DataCallbackResult::Continue;
    }
    // Koreksi drift kasar: batasi latensi bila antrean menumpuk (bisa klik kecil)
    const uint32_t queued = ring_.size();
    const uint32_t high = static_cast<uint32_t>(std::max(n, burst_)) * 4;
    if (queued > high) { ring_.skip(queued - high / 2); ++skips_; }
    if (!primed_ && ring_.size() >= static_cast<uint32_t>(n)) primed_ = true;
    const float target = gain_.load(std::memory_order_relaxed);
    const float sampleRate = static_cast<float>(s->getSampleRate());
    const float releaseCoeff = 1.f - std::exp(-1.f / (0.080f * sampleRate));
    constexpr float ceiling = 0.95f;
    bool starved = false;
    for (int i = 0; i < n; ++i) {
        Frame f{0.f, 0.f};
        if (primed_ && !ring_.pop(f)) starved = true;
        smoothGain_ += (target - smoothGain_) * 0.002f;

        const float preL = f.l * smoothGain_;
        const float preR = f.r * smoothGain_;
        const float peak = std::max(std::fabs(preL), std::fabs(preR));
        const float requiredLimiterGain = peak > ceiling ? ceiling / peak : 1.f;
        if (requiredLimiterGain < limiterGain_) {
            limiterGain_ = requiredLimiterGain;
        } else {
            limiterGain_ += (1.f - limiterGain_) * releaseCoeff;
        }

        const float l = preL * limiterGain_;
        const float r = preR * limiterGain_;
        if (ch == 1) {
            x[i] = 0.5f * (l + r);
        } else {
            x[i * ch] = l;
            x[i * ch + 1] = r;
            for (int c = 2; c < ch; ++c) x[i * ch + c] = 0.f;
        }
    }
    if (starved) ++underruns_;
    return DataCallbackResult::Continue;
}

std::string AudioEngine::stats() {
    if (!running_ || !in_ || !out_) return "";
    std::ostringstream o;
    auto xr = out_->getXRunCount();
    o << "Input aktual: " << (inChannels_ == 1 ? "Mono (Dual Mono di output)"
                                               : "2 kanal (stereo belum diverifikasi)")
      << ", id " << in_->getDeviceId()
      << "\nOutput aktual: " << outChannels_ << " kanal, id " << out_->getDeviceId()
      << "\n" << out_->getSampleRate() << " Hz, Float, burst " << burst_
      << ", " << convertToText(out_->getPerformanceMode())
      << ", " << convertToText(out_->getSharingMode())
      << std::fixed << std::setprecision(1)
      << "\nPeak input L/R: " << (peakL_.load() * 100.f) << "% / "
      << (peakR_.load() * 100.f) << "%"
      << " (" << 20.f * std::log10(std::max(peakL_.load(), 1.0e-6f)) << " / "
      << 20.f * std::log10(std::max(peakR_.load(), 1.0e-6f)) << " dBFS)"
      << "\nUnderrun " << underruns_ << ", overflow " << overflows_ << ", skip " << skips_
      << ", xRun " << (xr ? xr.value() : -1);
    return o.str();
}
