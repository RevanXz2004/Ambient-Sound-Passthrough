#include <cassert>
#include <cstdio>
#include <thread>
#include "../../main/cpp/AudioRingBuffer.h"

int main() {
    static RingBuffer<8> b;
    Frame f{};
    assert(!b.pop(f));                                   // kosong
    for (int i = 0; i < 8; ++i) assert(b.push({float(i), 0}));
    assert(!b.push({99, 0}));                            // penuh
    b.skip(3); assert(b.size() == 5 && b.pop(f) && f.l == 3);
    b.reset();
    for (int i = 0; i < 1000; ++i) { assert(b.push({float(i), 0})); assert(b.pop(f) && f.l == i); }  // wrap
    b.reset();
    std::thread p([] { for (int i = 0; i < 200000;) if (b.push({float(i), 0})) ++i; else std::this_thread::yield(); });
    for (int i = 0; i < 200000;) if (b.pop(f)) { assert(f.l == i); ++i; } else std::this_thread::yield();
    p.join();
    std::puts("ring buffer: LULUS");
}
