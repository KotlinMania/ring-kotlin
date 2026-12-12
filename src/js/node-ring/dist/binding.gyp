{
  "targets": [
    {
      "target_name": "ring_native",
      "sources": [
        "../src/ring_napi_module.cpp",
    "../src/ring_aead_aes_fallback_bindings.cpp",
    "../src/ring_aead_poly1305_ffi_fallback_bindings.cpp",
    "../src/ring_arithmetic_bigint_bindings.cpp",
    "../src/ring_arithmetic_bigint_modulus_bindings.cpp",
    "../src/ring_arithmetic_montgomery_bindings.cpp",
    "../src/ring_bb_bindings.cpp",
    "../src/ring_bb_common_test_bindings.cpp",
    "../src/ring_digest_sha2_sha2_32_bindings.cpp",
    "../src/ring_digest_sha2_sha2_64_bindings.cpp",
    "../src/ring_ec_curve25519_ed25519_signing_bindings.cpp",
    "../src/ring_ec_curve25519_ed25519_verification_bindings.cpp",
    "../src/ring_ec_curve25519_ops_bindings.cpp",
    "../src/ring_ec_curve25519_scalar_bindings.cpp",
    "../src/ring_ec_curve25519_x25519_bindings.cpp",
    "../src/ring_ec_suiteb_ops_common_test_bindings.cpp",
    "../src/ring_ec_suiteb_ops_p256_bindings.cpp",
    "../src/ring_ec_suiteb_ops_p384_bindings.cpp",
    "../src/ring_limb_bindings.cpp",
    "../src/ring_limb_common_test_bindings.cpp"
      ],
      "include_dirs": [
        "<!@(node -p \"require('node-addon-api').include\")"
      ],
      "dependencies": [
        "<!(node -p \"require('node-addon-api').gyp\")"
      ],
      "cflags!": [ "-fno-exceptions" ],
      "cflags_cc!": [ "-fno-exceptions" ],
      "defines": [ "NAPI_DISABLE_CPP_EXCEPTIONS" ],
      "conditions": [
        [
          "OS=='linux'",
          {
            "libraries": [ "-lm" ]
          }
        ]
      ],
      "xcode_settings": {
        "GCC_ENABLE_CPP_EXCEPTIONS": "YES",
        "CLANG_CXX_LIBRARY": "libc++",
        "MACOSX_DEPLOYMENT_TARGET": "11.0"
      }
    }
  ]
}
