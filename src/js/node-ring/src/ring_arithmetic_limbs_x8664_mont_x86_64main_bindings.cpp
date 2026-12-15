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
extern void ring_core_0_17_14__bn_mulx4x_mont(void*, void*, void*, void*, void*, uint64_t);
extern void ring_core_0_17_14__bn_mul4x_mont(void*, void*, void*, void*, void*, uint64_t);
extern void ring_core_0_17_14__bn_sqr8x_mont(void*, void*, uint64_t, void*, void*, uint64_t);
extern void ring_core_0_17_14__bn_scatter5(void*, uint64_t, void*, uint64_t);
extern void ring_core_0_17_14__bn_gather5(void*, uint64_t, void*, uint64_t);
extern void ring_core_0_17_14__bn_mul4x_mont_gather5(void*, void*, void*, void*, void*, uint64_t, uint64_t);
extern void ring_core_0_17_14__bn_mulx4x_mont_gather5(void*, void*, void*, void*, void*, uint64_t, uint64_t);
extern void ring_core_0_17_14__bn_power5_nohw(void*, void*, void*, void*, void*, uint64_t, uint64_t);
extern void ring_core_0_17_14__bn_powerx5(void*, void*, void*, void*, void*, uint64_t, uint64_t);
}

static Napi::Value ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMulx4xMont_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* r = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* a = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* b = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    void* n = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 3 ? km_napi_arg_u64(km_info[3]) : 0));
    void* n0 = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 4 ? km_napi_arg_u64(km_info[4]) : 0));
    uint64_t len = km_info.Length() > 5 ? km_napi_arg_u64(km_info[5]) : 0;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_mulx4x_mont(r, a, b, n, n0, len);
#else
    (void)r;
    (void)a;
    (void)b;
    (void)n;
    (void)n0;
    (void)len;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static Napi::Value ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMul4xMont_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* r = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* a = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* b = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    void* n = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 3 ? km_napi_arg_u64(km_info[3]) : 0));
    void* n0 = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 4 ? km_napi_arg_u64(km_info[4]) : 0));
    uint64_t len = km_info.Length() > 5 ? km_napi_arg_u64(km_info[5]) : 0;
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_mul4x_mont(r, a, b, n, n0, len);
#else
    (void)r;
    (void)a;
    (void)b;
    (void)n;
    (void)n0;
    (void)len;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static Napi::Value ringArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* rp = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* ap = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    uint64_t mulxAdxCapable = km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0;
    void* np = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 3 ? km_napi_arg_u64(km_info[3]) : 0));
    void* n0 = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 4 ? km_napi_arg_u64(km_info[4]) : 0));
    uint64_t num = km_info.Length() > 5 ? km_napi_arg_u64(km_info[5]) : 0;
#if (defined(__aarch64__) || defined(_M_ARM64)) || (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_sqr8x_mont(rp, ap, mulxAdxCapable, np, n0, num);
#else
    (void)rp;
    (void)ap;
    (void)mulxAdxCapable;
    (void)np;
    (void)n0;
    (void)num;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static Napi::Value ringArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* inp = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    uint64_t num = km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0;
    void* table = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    uint64_t power = km_info.Length() > 3 ? km_napi_arg_u64(km_info[3]) : 0;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_scatter5(inp, num, table, power);
#else
    (void)inp;
    (void)num;
    (void)table;
    (void)power;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static Napi::Value ringArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* out = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    uint64_t num = km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0;
    void* table = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    uint64_t power = km_info.Length() > 3 ? km_napi_arg_u64(km_info[3]) : 0;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_gather5(out, num, table, power);
#else
    (void)out;
    (void)num;
    (void)table;
    (void)power;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static Napi::Value ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* rp = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* ap = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* table = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    void* np = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 3 ? km_napi_arg_u64(km_info[3]) : 0));
    void* n0 = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 4 ? km_napi_arg_u64(km_info[4]) : 0));
    uint64_t num = km_info.Length() > 5 ? km_napi_arg_u64(km_info[5]) : 0;
    uint64_t power = km_info.Length() > 6 ? km_napi_arg_u64(km_info[6]) : 0;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_mul4x_mont_gather5(rp, ap, table, np, n0, num, power);
#else
    (void)rp;
    (void)ap;
    (void)table;
    (void)np;
    (void)n0;
    (void)num;
    (void)power;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static Napi::Value ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* rp = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* ap = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* table = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    void* np = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 3 ? km_napi_arg_u64(km_info[3]) : 0));
    void* n0 = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 4 ? km_napi_arg_u64(km_info[4]) : 0));
    uint64_t num = km_info.Length() > 5 ? km_napi_arg_u64(km_info[5]) : 0;
    uint64_t power = km_info.Length() > 6 ? km_napi_arg_u64(km_info[6]) : 0;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_mulx4x_mont_gather5(rp, ap, table, np, n0, num, power);
#else
    (void)rp;
    (void)ap;
    (void)table;
    (void)np;
    (void)n0;
    (void)num;
    (void)power;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static Napi::Value ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* rp = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* ap = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* table = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    void* np = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 3 ? km_napi_arg_u64(km_info[3]) : 0));
    void* n0 = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 4 ? km_napi_arg_u64(km_info[4]) : 0));
    uint64_t num = km_info.Length() > 5 ? km_napi_arg_u64(km_info[5]) : 0;
    uint64_t power = km_info.Length() > 6 ? km_napi_arg_u64(km_info[6]) : 0;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_power5_nohw(rp, ap, table, np, n0, num, power);
#else
    (void)rp;
    (void)ap;
    (void)table;
    (void)np;
    (void)n0;
    (void)num;
    (void)power;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static Napi::Value ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* rp = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* ap = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* table = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    void* np = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 3 ? km_napi_arg_u64(km_info[3]) : 0));
    void* n0 = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 4 ? km_napi_arg_u64(km_info[4]) : 0));
    uint64_t num = km_info.Length() > 5 ? km_napi_arg_u64(km_info[5]) : 0;
    uint64_t power = km_info.Length() > 6 ? km_napi_arg_u64(km_info[6]) : 0;
#if (defined(__x86_64__) || defined(_M_X64))
    ring_core_0_17_14__bn_powerx5(rp, ap, table, np, n0, num, power);
#else
    (void)rp;
    (void)ap;
    (void)table;
    (void)np;
    (void)n0;
    (void)num;
    (void)power;
    errno = ENOSYS;
#endif
    return km_env.Undefined();
}

static void register_arithmetic_limbs_x8664_mont_x86_64main_napi(Napi::Env env, Napi::Object exports) {
    exports.Set("ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMulx4xMont", Napi::Function::New(env, ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMulx4xMont_napi));
    exports.Set("ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMul4xMont", Napi::Function::New(env, ringArithmeticLimbsX8664MontX8664mainMulMont54xExternBnMul4xMont_napi));
    exports.Set("ringArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont", Napi::Function::New(env, ringArithmeticLimbsX8664MontX8664mainSqrMont5ExternBnSqr8xMont_napi));
    exports.Set("ringArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5", Napi::Function::New(env, ringArithmeticLimbsX8664MontX8664mainScatter5ExternBnScatter5_napi));
    exports.Set("ringArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5", Napi::Function::New(env, ringArithmeticLimbsX8664MontX8664mainGather5ExternBnGather5_napi));
    exports.Set("ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5", Napi::Function::New(env, ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMul4xMontGather5_napi));
    exports.Set("ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5", Napi::Function::New(env, ringArithmeticLimbsX8664MontX8664mainMulMontGather5AmmExternBnMulx4xMontGather5_napi));
    exports.Set("ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw", Napi::Function::New(env, ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPower5Nohw_napi));
    exports.Set("ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5", Napi::Function::New(env, ringArithmeticLimbsX8664MontX8664mainPower5AmmExternBnPowerx5_napi));
}

static KmNapiRegistrarNode registrar_node = { &register_arithmetic_limbs_x8664_mont_x86_64main_napi, nullptr };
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
