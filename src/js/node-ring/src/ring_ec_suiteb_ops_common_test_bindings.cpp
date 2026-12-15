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
extern void ring_core_0_17_14__p384_elem_sub(void*, void*, void*);
extern void ring_core_0_17_14__p384_elem_div_by_2(void*, void*);
extern void ring_core_0_17_14__p384_elem_neg(void*, void*);
extern void ring_core_0_17_14__p256_scalar_sqr_rep_mont(void*, void*, uint64_t);
extern void ring_core_0_17_14__p256_point_add_affine(void*, void*, void*);
extern void ring_core_0_17_14__p256_point_double(void*, void*);
extern void ring_core_0_17_14__p384_point_double(void*, void*);
}

static Napi::Value ringEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* r = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* a = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* b = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    ring_core_0_17_14__p384_elem_sub(r, a, b);
    return km_env.Undefined();
}

static Napi::Value ringEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* r = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* a = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    ring_core_0_17_14__p384_elem_div_by_2(r, a);
    return km_env.Undefined();
}

static Napi::Value ringEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* r = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* a = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    ring_core_0_17_14__p384_elem_neg(r, a);
    return km_env.Undefined();
}

static Napi::Value ringEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* r = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* a = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    uint64_t rep = km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0;
    ring_core_0_17_14__p256_scalar_sqr_rep_mont(r, a, rep);
    return km_env.Undefined();
}

static Napi::Value ringEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* r = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* a = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    void* b = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0));
    ring_core_0_17_14__p256_point_add_affine(r, a, b);
    return km_env.Undefined();
}

static Napi::Value ringEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* r = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* a = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    ring_core_0_17_14__p256_point_double(r, a);
    return km_env.Undefined();
}

static Napi::Value ringEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    void* r = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0));
    void* a = reinterpret_cast<void*>(static_cast<uintptr_t>(km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0));
    ring_core_0_17_14__p384_point_double(r, a);
    return km_env.Undefined();
}

static void register_ec_suiteb_ops_common_test_napi(Napi::Env env, Napi::Object exports) {
    exports.Set("ringEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub", Napi::Function::New(env, ringEcSuitebOpsCommonTestP384ElemSubTestExternP384ElemSub_napi));
    exports.Set("ringEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2", Napi::Function::New(env, ringEcSuitebOpsCommonTestP384ElemDivBy2TestExternP384ElemDivBy2_napi));
    exports.Set("ringEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg", Napi::Function::New(env, ringEcSuitebOpsCommonTestP384ElemNegTestExternP384ElemNeg_napi));
    exports.Set("ringEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont", Napi::Function::New(env, ringEcSuitebOpsCommonTestP256ScalarSquareTestExternP256ScalarSqrRepMont_napi));
    exports.Set("ringEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine", Napi::Function::New(env, ringEcSuitebOpsCommonTestP256PointSumMixedTestExternP256PointAddAffine_napi));
    exports.Set("ringEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble", Napi::Function::New(env, ringEcSuitebOpsCommonTestP256PointDoubleTestExternP256PointDouble_napi));
    exports.Set("ringEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble", Napi::Function::New(env, ringEcSuitebOpsCommonTestP384PointDoubleTestExternP384PointDouble_napi));
}

static KmNapiRegistrarNode registrar_node = { &register_ec_suiteb_ops_common_test_napi, nullptr };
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
