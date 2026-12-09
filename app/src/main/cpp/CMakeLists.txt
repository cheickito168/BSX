cmake_minimum_required(VERSION 3.22.1)

project(bsx_core LANGUAGES CXX)

add_library(
    bsx_core
    SHARED
    bsx_core.cpp
    CosmeticManager.cpp
)

target_include_directories(bsx_core PRIVATE include)
target_compile_features(bsx_core PRIVATE cxx_std_20)
target_compile_options(bsx_core PRIVATE -Wall -Wextra -Wpedantic)

find_library(log-lib log)
target_link_libraries(bsx_core PRIVATE ${log-lib})
