cmake_minimum_required(VERSION 3.20)
project(SystemMonitorNative LANGUAGES C CXX)

add_library(system_monitor_native SHARED
  src/system_monitor_abi.c
  src/system_info.cpp
)
target_include_directories(system_monitor_native PUBLIC include)
target_compile_features(system_monitor_native PUBLIC c_std_11 cxx_std_17)
target_compile_definitions(system_monitor_native PRIVATE SYSTEM_MONITOR_NATIVE_BUILD)
if(WIN32 AND CMAKE_SIZEOF_VOID_P EQUAL 4)
  target_sources(system_monitor_native PRIVATE src/system_monitor_native_x86.def)
endif()
set_target_properties(system_monitor_native PROPERTIES
  C_EXTENSIONS OFF
  CXX_EXTENSIONS OFF
  POSITION_INDEPENDENT_CODE ON
)

include(CTest)
if(BUILD_TESTING)
  add_subdirectory(tests)
endif()
