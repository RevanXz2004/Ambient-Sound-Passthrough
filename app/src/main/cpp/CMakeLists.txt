cmake_minimum_required(VERSION 3.22.1)
project(ambientsense LANGUAGES CXX)

add_library(ambientsense SHARED native-lib.cpp AudioEngine.cpp)
find_package(oboe REQUIRED CONFIG)
target_link_libraries(ambientsense PRIVATE oboe::oboe)
target_compile_features(ambientsense PRIVATE cxx_std_17)
target_compile_options(ambientsense PRIVATE -Wall -Wextra)
