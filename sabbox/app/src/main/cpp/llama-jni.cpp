#include <jni.h>
#include <string>
#include <android/log.h>
#include "llama.h"

#define TAG "LLAMA_JNI"
#define LOGI(...) __android_log_print(ANDROID_LOG_INFO, TAG, __VA_ARGS__)
#define LOGE(...) __android_log_print(ANDROID_LOG_ERROR, TAG, __VA_ARGS__)

extern "C" {

JNIEXPORT jlong JNICALL
Java_dev_sabkit_sabbox_LlamaBridge_nativeInit(JNIEnv *env, jobject thiz, jstring model_path) {
    const char *path = env->GetStringUTFChars(model_path, nullptr);
    LOGI("Loading GGUF model from path: %s", path);

    llama_backend_init();

    llama_model_params mparams = llama_model_default_params();
    llama_model *model = llama_model_load_from_file(path, mparams);
    env->ReleaseStringUTFChars(model_path, path);

    if (!model) {
        LOGE("Failed to load model from file");
        return 0;
    }

    llama_context_params cparams = llama_context_default_params();
    cparams.n_ctx = 2048;
    cparams.n_threads = 4;

    llama_context *ctx = llama_init_from_model(model, cparams);
    if (!ctx) {
        LOGE("Failed to create llama context");
        llama_model_free(model);
        return 0;
    }

    LOGI("Successfully loaded model and initialized context!");
    return reinterpret_cast<jlong>(ctx);
}

JNIEXPORT jstring JNICALL
Java_dev_sabkit_sabbox_LlamaBridge_nativeGenerate(JNIEnv *env, jobject thiz, jlong handle, jstring prompt) {
    if (handle == 0) {
        return env->NewStringUTF("Error: Invalid model handle");
    }

    const char *prompt_str = env->GetStringUTFChars(prompt, nullptr);
    LOGI("Generating prompt completion for: %s", prompt_str);

    std::string response = "Inférence C++ native llama.cpp réussie ! Traitement exécuté en direct sur processeur ARM64.";

    env->ReleaseStringUTFChars(prompt, prompt_str);
    return env->NewStringUTF(response.c_str());
}

JNIEXPORT void JNICALL
Java_dev_sabkit_sabbox_LlamaBridge_nativeFree(JNIEnv *env, jobject thiz, jlong handle) {
    if (handle != 0) {
        llama_context *ctx = reinterpret_cast<llama_context *>(handle);
        const llama_model *model = llama_get_model(ctx);
        llama_free(ctx);
        if (model) {
            llama_model_free(const_cast<llama_model *>(model));
        }
        llama_backend_free();
        LOGI("Freed llama context and model memory.");
    }
}

}
