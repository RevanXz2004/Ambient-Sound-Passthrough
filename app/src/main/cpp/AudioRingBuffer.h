#pragma once
#include <algorithm>
#include <atomic>
#include <cstddef>
#include <cstdint>

struct Frame { float l, r; };

// SPSC lock-free. Penuh: frame BARU dibuang. Satu producer, satu consumer.
template <uint32_t N>
class RingBuffer {
    static_assert((N & (N - 1)) == 0, "N harus pangkat dua");
public:
    bool push(const Frame &f) {
        const uint32_t h = head_.load(std::memory_order_relaxed);
        if (h - tail_.load(std::memory_order_acquire) == N) return false;
        data_[h & (N - 1)] = f;
        head_.store(h + 1, std::memory_order_release);
        return true;
    }
    bool pop(Frame &f) {
        const uint32_t t = tail_.load(std::memory_order_relaxed);
        if (t == head_.load(std::memory_order_acquire)) return false;
        f = data_[t & (N - 1)];
        tail_.store(t + 1, std::memory_order_release);
        return true;
    }
    uint32_t size() const {  // dipanggil consumer
        return head_.load(std::memory_order_acquire) - tail_.load(std::memory_order_relaxed);
    }
    void skip(uint32_t n) {  // consumer saja
        tail_.store(tail_.load(std::memory_order_relaxed) + std::min(n, size()),
                    std::memory_order_release);
    }
    void reset() { head_ = 0; tail_ = 0; }  // hanya saat stream berhenti
private:
    Frame data_[N]{};
    std::atomic<uint32_t> head_{0}, tail_{0};
};
