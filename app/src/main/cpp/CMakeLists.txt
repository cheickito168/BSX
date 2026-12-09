cmake_minimum_required(VERSION 3.22)
project(bsx C)

set(CMAKE_C_STANDARD 11)
set(CMAKE_C_FLAGS "${CMAKE_C_FLAGS} -O2 -fvisibility=hidden -fno-stack-protector -Wno-unused-parameter -Wno-int-conversion")

add_library(bskinj SHARED payload.c)
target_link_libraries(bskinj log dl)
set_target_properties(bskinj PROPERTIES OUTPUT_NAME "bskinj")

add_executable(bsxinject inject.c)
target_link_libraries(bsxinject dl)
set_target_properties(bsxinject PROPERTIES
    PREFIX "lib"
    SUFFIX ".so"
    POSITION_INDEPENDENT_CODE ON
    RUNTIME_OUTPUT_DIRECTORY "${CMAKE_LIBRARY_OUTPUT_DIRECTORY}")
