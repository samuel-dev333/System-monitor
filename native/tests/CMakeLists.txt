add_executable(native_smoke native_smoke.cpp)
target_link_libraries(native_smoke PRIVATE system_monitor_native)
target_compile_features(native_smoke PRIVATE cxx_std_17)

add_executable(native_c_abi native_c_abi.c)
target_link_libraries(native_c_abi PRIVATE system_monitor_native)
target_compile_features(native_c_abi PRIVATE c_std_11)

enable_testing()
add_test(NAME native_cpp_smoke COMMAND native_smoke)
add_test(NAME native_c_abi COMMAND native_c_abi)
