#pragma once
#include <oboe/Oboe.h>
#include <atomic>
#include <memory>
#include <string>
#include "AudioRingBuffer.h"

class AudioEngine : public oboe::AudioStreamDataCallback,
                    public oboe::AudioStreamErrorCallback {
public:
    std::string start(int inputDeviceId = -1);  // -1 = Android default input
    void stop();
    bool running() const { return running_; }
    bool failed() const { return failed_; }
    void setGain(float g) { gain_.store((g >= 0.f && g <= 4.f) ? g : 0.f, std::memory_order_relaxed); }
    std::string stats();

    oboe::DataCallbackResult onAudioReady(oboe::AudioStream *s, void *data, int32_t n) override;
    void onErrorAfterClose(oboe::AudioStream *, oboe::Result) override { failed_ = true; }

private:
    oboe::Result openInput(int channels, int rate, int deviceId, oboe::SharingMode sharing);
    std::shared_ptr<oboe::AudioStream> in_, out_;
    RingBuffer<8192> ring_;
    std::atomic<bool> running_{false}, failed_{false};
    std::atomic<float> gain_{0.3f}, peakL_{0.f}, peakR_{0.f};
    std::atomic<uint32_t> underruns_{0}, overflows_{0}, skips_{0};
    int inChannels_ = 0, outChannels_ = 0, burst_ = 0;  // tetap selama stream jalan
    int requestedInputDeviceId_ = -1;
    float smoothGain_ = 1.f;  // hanya output callback
    float limiterGain_ = 1.f; // limiter stereo-linked; hanya output callback
    bool primed_ = false;     // hanya output callback
};
