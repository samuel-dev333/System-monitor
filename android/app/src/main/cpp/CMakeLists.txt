cmake_minimum_required(VERSION 3.22.1)
project(SystemMonitorAndroidNative LANGUAGES CXX)

get_filename_component(REPOSITORY_ROOT "${CMAKE_CURRENT_SOURCE_DIR}/../../../../../" ABSOLUTE)

add_library(system_monitor_android SHARED
    native_bridge.cpp
    "${REPOSITORY_ROOT}/native/src/system_info.cpp"
)

target_include_directories(system_monitor_android PRIVATE
    "${REPOSITORY_ROOT}/native/include"
)
target_compile_features(system_monitor_android PRIVATE cxx_std_17)
set_target_properties(system_monitor_android PROPERTIES CXX_EXTENSIONS OFF)
