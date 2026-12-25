#include <jni.h>
#include <mutex>
#include "AudioEngine.h"

// Objek statis: tidak pernah dihancurkan saat callback masih bisa mengaksesnya.
static AudioEngine gEngine;
static std::mutex gLock;  // hanya control thread, tidak dipakai di callback

#define JNI(ret, name) extern "C" JNIEXPORT ret JNICALL Java_com_ambientsense_audio_NativeAudioEngine_##name

JNI(jstring, nativeInfo)(JNIEnv *env, jobject) { return env->NewStringUTF("JNI OK (C++17)"); }
JNI(jstring, nativeStart)(JNIEnv *env, jobject, jint inputDeviceId) {
    std::lock_guard<std::mutex> g(gLock);
    return env->NewStringUTF(gEngine.start(static_cast<int>(inputDeviceId)).c_str());
}
JNI(void, nativeStop)(JNIEnv *, jobject) { std::lock_guard<std::mutex> g(gLock); gEngine.stop(); }
JNI(void, nativeSetGain)(JNIEnv *, jobject, jfloat v) { gEngine.setGain(v); }
JNI(jboolean, nativeRunning)(JNIEnv *, jobject) { return gEngine.running(); }
JNI(jboolean, nativeFailed)(JNIEnv *, jobject) { return gEngine.failed(); }
JNI(jstring, nativeStats)(JNIEnv *env, jobject) {
    std::lock_guard<std::mutex> g(gLock);
    return env->NewStringUTF(gEngine.stats().c_str());
}
