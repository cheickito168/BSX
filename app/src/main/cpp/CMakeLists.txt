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
    RUNTIME_OUTPUT_DIRECTORY "${CMAKE_LIBRARY_OUTPUT_DIRECTORY}")cmake_minimum_required(VERSION 3.22.1)
project(bsx_native LANGUAGES C)

add_library(bsx_native SHARED diagnostics.c)

find_library(log-lib log)

target_compile_features(bsx_native PRIVATE c_std_11)
target_compile_options(bsx_native PRIVATE -Wall -Wextra -Werror)
target_link_libraries(bsx_native PRIVATE ${log-lib})
