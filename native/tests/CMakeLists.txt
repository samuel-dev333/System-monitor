add_executable(native_smoke native_smoke.cpp)
target_link_libraries(native_smoke PRIVATE system_monitor_native)
enable_testing()
add_test(NAME native_smoke COMMAND native_smoke)
