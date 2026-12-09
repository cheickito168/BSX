cmake_minimum_required(VERSION 3.22.1)
project(BSX_Core)

add_library(
    bsx_core
    SHARED
    native-lib.cpp
    bsx_core.cpp
)

find_library(log-lib log)

target_link_libraries(bsx_core ${log-lib})
