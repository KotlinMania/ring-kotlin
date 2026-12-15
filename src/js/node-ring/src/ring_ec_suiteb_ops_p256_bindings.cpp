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
extern void ring_core_0_17_14__p256_point_mul_base(void*, void*);
extern void ring_core_0_17_14__p256_point_mul_base_vartime(void*, void*);
extern void ring_core_0_17_14__p256_mul_mont(void*, void*, void*);
extern void ring_core_0_17_14__p256_sqr_mont(void*, void*);
extern void ring_core_0_17_14__p256_point_add(void*, void*, void*);
extern void ring_core_0_17_14__p256_point_mul(void*, void*, void*, void*);
extern void ring_core_0_17_14__p256_scalar_mul_mont(void*, void*, void*);
extern void ring_core_0_17_14__p256_scalar_sqr_rep_mont(void*, void*, uint64_t);
}

static Napi::Value ringEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* r = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* gScalar = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    ring_core_0_17_14__p256_point_mul_base(r, gScalar);
    return km_env.Undefined();
}

static Napi::Value ringEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* r = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* gScalar = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__p256_point_mul_base_vartime(r, gScalar);
#else
    (void)r;
    (void)gScalar;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static Napi::Value ringEcSuitebOpsP256P256MulMont_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* r = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* a = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* b = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    ring_core_0_17_14__p256_mul_mont(r, a, b);
    return km_env.Undefined();
}

static Napi::Value ringEcSuitebOpsP256P256SqrMont_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* r = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* a = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    ring_core_0_17_14__p256_sqr_mont(r, a);
    return km_env.Undefined();
}

static Napi::Value ringEcSuitebOpsP256P256PointAdd_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* r = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* a = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* b = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    ring_core_0_17_14__p256_point_add(r, a, b);
    return km_env.Undefined();
}

static Napi::Value ringEcSuitebOpsP256P256PointMul_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* r = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* pScalar = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* pX = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    void* pY = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 3 ? km_napi_arg_u64(km_info[3]) : 0));
    ring_core_0_17_14__p256_point_mul(r, pScalar, pX, pY);
    return km_env.Undefined();
}

static Napi::Value ringEcSuitebOpsP256P256ScalarMulMont_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* r = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* a = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* b = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    ring_core_0_17_14__p256_scalar_mul_mont(r, a, b);
    return km_env.Undefined();
}

static Napi::Value ringEcSuitebOpsP256P256ScalarSqrRepMont_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* r = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* a = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    uint64_t rep = km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0;
    ring_core_0_17_14__p256_scalar_sqr_rep_mont(r, a, rep);
    return km_env.Undefined();
}

static void register_ec_suiteb_ops_p256_napi(Napi::Env env, Napi::Object exports) {
    exports.Set("ringEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase", Napi::Function::New(env, ringEcSuitebOpsP256P256PointMulBaseImplExternP256PointMulBase_napi));
    exports.Set("ringEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime", Napi::Function::New(env, ringEcSuitebOpsP256PointMulBaseVartimeExternP256PointMulBaseVartime_napi));
    exports.Set("ringEcSuitebOpsP256P256MulMont", Napi::Function::New(env, ringEcSuitebOpsP256P256MulMont_napi));
    exports.Set("ringEcSuitebOpsP256P256SqrMont", Napi::Function::New(env, ringEcSuitebOpsP256P256SqrMont_napi));
    exports.Set("ringEcSuitebOpsP256P256PointAdd", Napi::Function::New(env, ringEcSuitebOpsP256P256PointAdd_napi));
    exports.Set("ringEcSuitebOpsP256P256PointMul", Napi::Function::New(env, ringEcSuitebOpsP256P256PointMul_napi));
    exports.Set("ringEcSuitebOpsP256P256ScalarMulMont", Napi::Function::New(env, ringEcSuitebOpsP256P256ScalarMulMont_napi));
    exports.Set("ringEcSuitebOpsP256P256ScalarSqrRepMont", Napi::Function::New(env, ringEcSuitebOpsP256P256ScalarSqrRepMont_napi));
}

static KmNapiRegistrarNode registrar_node = { &register_ec_suiteb_ops_p256_napi, nullptr };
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
