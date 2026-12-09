cmake_minimum_required(VERSION 3.18.1)

project("bsx_core")

add_library(bsx_core SHARED bsx_core.cpp)

target_link_libraries(bsx_core jnigraphics log)
