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
extern int32_t ring_core_0_17_14__aes_hw_set_encrypt_key_alt(void*, int, void*);
extern int32_t ring_core_0_17_14__aes_hw_set_encrypt_key_base(void*, int, void*);
extern void ring_core_0_17_14__aes_hw_ctr32_encrypt_blocks(void*, void*, uint64_t, void*, void*);
}

static Napi::Value ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyAlt_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* userKey = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* bits = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* key = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__i386__) || defined(_M_IX86)) || (defined(__x86_64__) || defined(_M_X64))
    int32_t km_res = ring_core_0_17_14__aes_hw_set_encrypt_key_alt(userKey, *(int*)bits, key);
#else
    (void)userKey;
    (void)bits;
    (void)key;
    errno = ENOSYS;
    int32_t km_res = -1;
#endif
    return Napi::Number::New(km_env, static_cast<int32_t>(km_res));
}

static Napi::Value ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyBase_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* userKey = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* bits = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* key = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__i386__) || defined(_M_IX86)) || (defined(__x86_64__) || defined(_M_X64))
    int32_t km_res = ring_core_0_17_14__aes_hw_set_encrypt_key_base(userKey, *(int*)bits, key);
#else
    (void)userKey;
    (void)bits;
    (void)key;
    errno = ENOSYS;
    int32_t km_res = -1;
#endif
    return Napi::Number::New(km_env, static_cast<int32_t>(km_res));
}

static Napi::Value ringAeadAesHwX8664mainCtr32EncryptWithinExternAesHwCtr32EncryptBlocks_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* input = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* output = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    uint64_t blocks = km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0;
    void* key = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 3 ? km_napi_arg_u64(km_info[3]) : 0));
    void* ivec = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 4 ? km_napi_arg_u64(km_info[4]) : 0));
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__i386__) || defined(_M_IX86)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__aes_hw_ctr32_encrypt_blocks(input, output, blocks, key, ivec);
#else
    (void)input;
    (void)output;
    (void)blocks;
    (void)key;
    (void)ivec;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static void register_aead_aes_hw_x86_64main_napi(Napi::Env env, Napi::Object exports) {
    exports.Set("ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyAlt", Napi::Function::New(env, ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyAlt_napi));
    exports.Set("ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyBase", Napi::Function::New(env, ringAeadAesHwX8664mainNewExternAesHwSetEncryptKeyBase_napi));
    exports.Set("ringAeadAesHwX8664mainCtr32EncryptWithinExternAesHwCtr32EncryptBlocks", Napi::Function::New(env, ringAeadAesHwX8664mainCtr32EncryptWithinExternAesHwCtr32EncryptBlocks_napi));
}

static KmNapiRegistrarNode registrar_node = { &register_aead_aes_hw_x86_64main_napi, nullptr };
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
