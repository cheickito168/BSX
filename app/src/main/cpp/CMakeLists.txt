cmake_minimum_required(VERSION 3.22.1)
project(bsx_native LANGUAGES C)

add_library(bsx_native SHARED diagnostics.c)

find_library(log-lib log)

target_compile_features(bsx_native PRIVATE c_std_11)
target_compile_options(bsx_native PRIVATE -Wall -Wextra -Werror)
target_link_libraries(bsx_native PRIVATE ${log-lib})
