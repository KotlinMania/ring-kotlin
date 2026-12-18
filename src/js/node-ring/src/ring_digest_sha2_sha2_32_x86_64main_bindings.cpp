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
extern void ring_core_0_17_14__sha256_block_data_order_nohw(void*, void*, size_t);
extern void ring_core_0_17_14__sha256_block_data_order_ssse3(void*, void*, size_t);
extern void ring_core_0_17_14__sha256_block_data_order_avx(void*, void*, size_t);
extern void ring_core_0_17_14__sha256_block_data_order_hw(void*, void*, size_t);
}

static Napi::Value ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderNohw_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* state = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* data = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    uint64_t num = km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0;
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__arm__) || defined(_M_ARM)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__sha256_block_data_order_nohw(state, data, num);
#else
    (void)state;
    (void)data;
    (void)num;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static Napi::Value ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderSsse3_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* state = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* data = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    uint64_t num = km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__sha256_block_data_order_ssse3(state, data, num);
#else
    (void)state;
    (void)data;
    (void)num;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static Napi::Value ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderAvx_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* state = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* data = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    uint64_t num = km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__sha256_block_data_order_avx(state, data, num);
#else
    (void)state;
    (void)data;
    (void)num;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static Napi::Value ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderHw_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* state = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* data = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    uint64_t num = km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0;
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__sha256_block_data_order_hw(state, data, num);
#else
    (void)state;
    (void)data;
    (void)num;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static void register_digest_sha2_sha2_32_x86_64main_napi(Napi::Env env, Napi::Object exports) {
    exports.Set("ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderNohw", Napi::Function::New(env, ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderNohw_napi));
    exports.Set("ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderSsse3", Napi::Function::New(env, ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderSsse3_napi));
    exports.Set("ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderAvx", Napi::Function::New(env, ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderAvx_napi));
    exports.Set("ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderHw", Napi::Function::New(env, ringDigestSha2Sha232X8664mainBlockDataOrder32ExternSha256BlockDataOrderHw_napi));
}

static KmNapiRegistrarNode registrar_node = { &register_digest_sha2_sha2_32_x86_64main_napi, nullptr };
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
