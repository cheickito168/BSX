cmake_minimum_required(VERSION 3.22.1)

project(bsx_core LANGUAGES CXX)

add_library(bsx_core SHARED bsx_core.cpp)
target_compile_features(bsx_core PRIVATE cxx_std_17)

find_library(log-lib log)
target_link_libraries(bsx_core PRIVATE \${log-lib})