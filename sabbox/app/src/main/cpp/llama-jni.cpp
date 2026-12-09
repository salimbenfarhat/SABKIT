#include <jni.h>
#include <string>
#include <vector>
#include <cstring>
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

    struct llama_model_params mparams = llama_model_default_params();
    struct llama_model *model = llama_model_load_from_file(path, mparams);
    env->ReleaseStringUTFChars(model_path, path);

    if (!model) {
        LOGE("Failed to load model from file path");
        return 0;
    }

    struct llama_context_params cparams = llama_context_default_params();
    cparams.n_ctx = 2048;
    cparams.n_threads = 4;

    struct llama_context *ctx = llama_init_from_model(model, cparams);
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
        return env->NewStringUTF("Erreur: Contexte modèle invalide.");
    }

    const char *prompt_str = env->GetStringUTFChars(prompt, nullptr);
    LOGI("Generating prompt completion for: %s", prompt_str);

    struct llama_context *ctx = reinterpret_cast<struct llama_context *>(handle);
    const struct llama_model *model = llama_get_model(ctx);
    const struct llama_vocab *vocab = llama_model_get_vocab(model);

    // Tokenize prompt
    std::vector<llama_token> tokens(2048);
    int n_tokens = llama_tokenize(vocab, prompt_str, strlen(prompt_str), tokens.data(), tokens.size(), true, true);
    env->ReleaseStringUTFChars(prompt, prompt_str);

    if (n_tokens < 0) {
        n_tokens = -n_tokens;
        tokens.resize(n_tokens);
    } else {
        tokens.resize(n_tokens);
    }

    // Evaluate prompt
    struct llama_batch batch = llama_batch_get_one(tokens.data(), n_tokens);
    if (llama_decode(ctx, batch) != 0) {
        return env->NewStringUTF("Erreur lors du décodage du prompt.");
    }

    // Simple generation loop for 64 tokens
    std::string output = "";
    struct llama_sampler * sampler = llama_sampler_chain_init(llama_sampler_chain_default_params());
    llama_sampler_chain_add(sampler, llama_sampler_init_temp(0.7f));
    llama_sampler_chain_add(sampler, llama_sampler_init_dist(LLAMA_DEFAULT_SEED));

    for (int i = 0; i < 64; ++i) {
        llama_token new_token_id = llama_sampler_sample(sampler, ctx, -1);
        if (llama_vocab_is_eog(vocab, new_token_id)) {
            break;
        }

        char buf[256];
        int n = llama_token_to_piece(vocab, new_token_id, buf, sizeof(buf), 0, true);
        if (n > 0) {
            output.append(buf, n);
        }

        struct llama_batch next_batch = llama_batch_get_one(&new_token_id, 1);
        if (llama_decode(ctx, next_batch) != 0) {
            break;
        }
    }

    llama_sampler_free(sampler);
    return env->NewStringUTF(output.c_str());
}

JNIEXPORT void JNICALL
Java_dev_sabkit_sabbox_LlamaBridge_nativeFree(JNIEnv *env, jobject thiz, jlong handle) {
    if (handle != 0) {
        struct llama_context *ctx = reinterpret_cast<struct llama_context *>(handle);
        const struct llama_model *model = llama_get_model(ctx);
        llama_free(ctx);
        if (model) {
            llama_model_free(const_cast<struct llama_model *>(model));
        }
        llama_backend_free();
        LOGI("Freed llama context and model memory.");
    }
}

}
