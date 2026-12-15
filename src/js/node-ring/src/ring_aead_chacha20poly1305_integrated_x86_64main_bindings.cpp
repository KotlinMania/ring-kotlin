#if defined(__x86_64__) || defined(_M_X64)
#ifndef _GNU_SOURCE
#define _GNU_SOURCE
#endif
#include <napi.h>
#include <cstdint>
#include <cstddef>
#include <cstdlib>
#include <cstring>
#include <cerrno>
#include <string>
#ifdef _WIN32
#ifndef WIN32_LEAN_AND_MEAN
#define WIN32_LEAN_AND_MEAN
#endif
#include <windows.h>
#else
#include <dlfcn.h>
#ifndef RTLD_DEFAULT
#define RTLD_DEFAULT ((void*)0)
#endif
#endif

struct KmNapiRegistrarNode {
    void (*register_fn)(Napi::Env, Napi::Object);
    KmNapiRegistrarNode* next;
};
#if defined(__GNUC__) || defined(__clang__)
__attribute__((visibility("hidden")))
#endif
extern KmNapiRegistrarNode* km_napi_registrar_head;

namespace {

[[maybe_unused]] static inline int64_t km_napi_arg_i64(const Napi::Value& v) {
    if (v.IsNull() || v.IsUndefined()) return 0;
    if (v.IsString()) {
        std::string s = v.As<Napi::String>().Utf8Value();
        return static_cast<int64_t>(std::strtoll(s.c_str(), nullptr, 10));
    }
    if (v.IsNumber()) return v.As<Napi::Number>().Int64Value();
    return 0;
}

[[maybe_unused]] static inline uint64_t km_napi_arg_u64(const Napi::Value& v) {
    if (v.IsNull() || v.IsUndefined()) return 0;
    if (v.IsString()) {
        std::string s = v.As<Napi::String>().Utf8Value();
        return static_cast<uint64_t>(std::strtoull(s.c_str(), nullptr, 10));
    }
    if (v.IsNumber()) return static_cast<uint64_t>(v.As<Napi::Number>().Int64Value());
    return 0;
}

/* Defined by the crate's own C or assembly, which this port compiles and links. */
extern "C" {
extern void ring_core_0_17_14__chacha20_poly1305_seal_avx2(void*, void*, uint64_t, void*, uint64_t, void*);
extern void ring_core_0_17_14__chacha20_poly1305_seal_sse41(void*, void*, uint64_t, void*, uint64_t, void*);
extern void ring_core_0_17_14__chacha20_poly1305_open_avx2(void*, void*, uint64_t, void*, uint64_t, void*);
extern void ring_core_0_17_14__chacha20_poly1305_open_sse41(void*, void*, uint64_t, void*, uint64_t, void*);
}

static Napi::Value ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealAvx2_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* outCiphertext = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* plaintext = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    uint64_t plaintextLen = km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0;
    void* ad = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 3 ? km_napi_arg_u64(km_info[3]) : 0));
    uint64_t adLen = km_info.Length() > 4 ? km_napi_arg_u64(km_info[4]) : 0;
    void* data = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 5 ? km_napi_arg_u64(km_info[5]) : 0));
#if !(defined(__aarch64__) || defined(_M_ARM64))
    ring_core_0_17_14__chacha20_poly1305_seal_avx2(outCiphertext, plaintext, plaintextLen, ad, adLen, data);
#else
    (void)outCiphertext;
    (void)plaintext;
    (void)plaintextLen;
    (void)ad;
    (void)adLen;
    (void)data;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static Napi::Value ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealSse41_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* outCiphertext = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* plaintext = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    uint64_t plaintextLen = km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0;
    void* ad = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 3 ? km_napi_arg_u64(km_info[3]) : 0));
    uint64_t adLen = km_info.Length() > 4 ? km_napi_arg_u64(km_info[4]) : 0;
    void* data = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 5 ? km_napi_arg_u64(km_info[5]) : 0));
#if !(defined(__aarch64__) || defined(_M_ARM64))
    ring_core_0_17_14__chacha20_poly1305_seal_sse41(outCiphertext, plaintext, plaintextLen, ad, adLen, data);
#else
    (void)outCiphertext;
    (void)plaintext;
    (void)plaintextLen;
    (void)ad;
    (void)adLen;
    (void)data;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static Napi::Value ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenAvx2_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* outPlaintext = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* ciphertext = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    uint64_t plaintextLen = km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0;
    void* ad = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 3 ? km_napi_arg_u64(km_info[3]) : 0));
    uint64_t adLen = km_info.Length() > 4 ? km_napi_arg_u64(km_info[4]) : 0;
    void* data = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 5 ? km_napi_arg_u64(km_info[5]) : 0));
#if !(defined(__aarch64__) || defined(_M_ARM64))
    ring_core_0_17_14__chacha20_poly1305_open_avx2(outPlaintext, ciphertext, plaintextLen, ad, adLen, data);
#else
    (void)outPlaintext;
    (void)ciphertext;
    (void)plaintextLen;
    (void)ad;
    (void)adLen;
    (void)data;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static Napi::Value ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenSse41_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* outPlaintext = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* ciphertext = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    uint64_t plaintextLen = km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0;
    void* ad = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 3 ? km_napi_arg_u64(km_info[3]) : 0));
    uint64_t adLen = km_info.Length() > 4 ? km_napi_arg_u64(km_info[4]) : 0;
    void* data = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 5 ? km_napi_arg_u64(km_info[5]) : 0));
#if !(defined(__aarch64__) || defined(_M_ARM64))
    ring_core_0_17_14__chacha20_poly1305_open_sse41(outPlaintext, ciphertext, plaintextLen, ad, adLen, data);
#else
    (void)outPlaintext;
    (void)ciphertext;
    (void)plaintextLen;
    (void)ad;
    (void)adLen;
    (void)data;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static void register_aead_chacha20poly1305_integrated_x86_64main_napi(Napi::Env env, Napi::Object exports) {
    exports.Set("ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealAvx2", Napi::Function::New(env, ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealAvx2_napi));
    exports.Set("ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealSse41", Napi::Function::New(env, ringAeadChacha20poly1305IntegratedX8664mainSealExternChacha20Poly1305SealSse41_napi));
    exports.Set("ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenAvx2", Napi::Function::New(env, ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenAvx2_napi));
    exports.Set("ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenSse41", Napi::Function::New(env, ringAeadChacha20poly1305IntegratedX8664mainOpenExternChacha20Poly1305OpenSse41_napi));
}

static KmNapiRegistrarNode registrar_node = { &register_aead_chacha20poly1305_integrated_x86_64main_napi, nullptr };
struct KmNapiAutoRegister {
    KmNapiAutoRegister() {
        registrar_node.next = km_napi_registrar_head;
        km_napi_registrar_head = &registrar_node;
    }
};
static KmNapiAutoRegister auto_register_instance;

} // namespace

#ifdef KM_NAPI_STANDALONE_MODULE
#if defined(__GNUC__) || defined(__clang__)
__attribute__((visibility("hidden")))
#endif
KmNapiRegistrarNode* km_napi_registrar_head = nullptr;
static Napi::Object KmNapiStandaloneInit(Napi::Env env, Napi::Object exports) {
    for (KmNapiRegistrarNode* cur = km_napi_registrar_head; cur != nullptr; cur = cur->next) {
        cur->register_fn(env, exports);
    }
    return exports;
}
NODE_API_MODULE(NODE_GYP_MODULE_NAME, KmNapiStandaloneInit)
#endif
#endif /* defined(__x86_64__) || defined(_M_X64) */
