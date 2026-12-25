#include <jni.h>

extern "C" JNIEXPORT jstring JNICALL
Java_com_ambientsense_audio_NativeAudioEngine_nativeInfo(JNIEnv *env, jobject /* thiz */) {
    return env->NewStringUTF("JNI OK (C++17)");
}
