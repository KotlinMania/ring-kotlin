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
extern uint64_t ring_core_0_17_14__LIMBS_window5_split_window(uint64_t, uint64_t, size_t);
extern uint64_t ring_core_0_17_14__LIMBS_window5_unsplit_window(uint64_t, size_t);
}

static Napi::Value ringLimbAllocMainFold5BitWindowsExternLimbsWindow5SplitWindow_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    uint64_t lowerLimb = km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0;
    uint64_t higherLimb = km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0;
    uint64_t indexWithinWord = km_info.Length() > 2 ? km_napi_arg_u64(km_info[2]) : 0;
    uint64_t km_res = ring_core_0_17_14__LIMBS_window5_split_window(lowerLimb, higherLimb, indexWithinWord);
    return Napi::String::New(km_env, std::to_string(static_cast<uint64_t>(km_res)));
}

static Napi::Value ringLimbAllocMainFold5BitWindowsExternLimbsWindow5UnsplitWindow_napi(const Napi::CallbackInfo& km_info) {
    Napi::Env km_env = km_info.Env();
    uint64_t limb = km_info.Length() > 0 ? km_napi_arg_u64(km_info[0]) : 0;
    uint64_t indexWithinWord = km_info.Length() > 1 ? km_napi_arg_u64(km_info[1]) : 0;
    uint64_t km_res = ring_core_0_17_14__LIMBS_window5_unsplit_window(limb, indexWithinWord);
    return Napi::String::New(km_env, std::to_string(static_cast<uint64_t>(km_res)));
}

static void register_limb_alloc_main_napi(Napi::Env env, Napi::Object exports) {
    exports.Set("ringLimbAllocMainFold5BitWindowsExternLimbsWindow5SplitWindow", Napi::Function::New(env, ringLimbAllocMainFold5BitWindowsExternLimbsWindow5SplitWindow_napi));
    exports.Set("ringLimbAllocMainFold5BitWindowsExternLimbsWindow5UnsplitWindow", Napi::Function::New(env, ringLimbAllocMainFold5BitWindowsExternLimbsWindow5UnsplitWindow_napi));
}

static KmNapiRegistrarNode registrar_node = { &register_limb_alloc_main_napi, nullptr };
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
