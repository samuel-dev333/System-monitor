cmake_minimum_required(VERSION 3.20)
project(SystemMonitorNative LANGUAGES CXX)

add_library(system_monitor_native STATIC src/system_info.cpp)
target_include_directories(system_monitor_native PUBLIC include)
target_compile_features(system_monitor_native PUBLIC cxx_std_17)
set_target_properties(system_monitor_native PROPERTIES
  CXX_EXTENSIONS OFF
  POSITION_INDEPENDENT_CODE ON
)

include(CTest)
if(BUILD_TESTING)
  add_subdirectory(tests)
endif()
