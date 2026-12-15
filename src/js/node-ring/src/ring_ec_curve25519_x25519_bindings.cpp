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
extern void ring_core_0_17_14__x25519_public_from_private_generic_masked(void*, void*, int32_t);
extern void ring_core_0_17_14__x25519_scalar_mult_generic_masked(void*, void*, void*);
extern void ring_core_0_17_14__x25519_scalar_mult_adx(void*, void*, void*);
}

static Napi::Value ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* publicKeyOut = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* privateKey = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    int32_t useAdx = static_cast<int32_t>(km_info.Length() > 2 ? km_info[2].ToNumber().Int32Value() : 0);
    ring_core_0_17_14__x25519_public_from_private_generic_masked(publicKeyOut, privateKey, useAdx);
    return km_env.Undefined();
}

static Napi::Value ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* out = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* scalar = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* point = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    ring_core_0_17_14__x25519_scalar_mult_generic_masked(out, scalar, point);
    return km_env.Undefined();
}

static Napi::Value ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* out = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* scalar = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* point = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
#if (defined(__x86_64__) || defined(_M_X64)) && !defined(_WIN32)
    ring_core_0_17_14__x25519_scalar_mult_adx(out, scalar, point);
#else
    (void)out;
    (void)scalar;
    (void)point;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static void register_ec_curve25519_x25519_napi(Napi::Env env, Napi::Object exports) {
    exports.Set("ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked", Napi::Function::New(env, ringEcCurve25519X25519X25519PublicFromPrivateExternX25519PublicFromPrivateGenericMasked_napi));
    exports.Set("ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked", Napi::Function::New(env, ringEcCurve25519X25519ScalarMultExternX25519ScalarMultGenericMasked_napi));
    exports.Set("ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx", Napi::Function::New(env, ringEcCurve25519X25519ScalarMultExternX25519ScalarMultAdx_napi));
}

static KmNapiRegistrarNode registrar_node = { &register_ec_curve25519_x25519_napi, nullptr };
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
