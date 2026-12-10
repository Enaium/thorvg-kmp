cmake_minimum_required(VERSION 3.16)

project(thorvg-kmp-jni CXX)

set(CMAKE_CXX_STANDARD 17)
set(CMAKE_CXX_STANDARD_REQUIRED ON)

if(NOT DEFINED THORVG_INCLUDE_DIR)
    set(THORVG_INCLUDE_DIR "${CMAKE_CURRENT_SOURCE_DIR}/../thorvg/src/bindings/capi")
endif()

if(NOT DEFINED THORVG_LIBRARY)
    message(FATAL_ERROR "THORVG_LIBRARY must point at the ThorVG static archive built by Gradle")
endif()

add_library(thorvg_jni SHARED thorvg_jni.cpp)

# The C API header decorates functions with dllimport unless TVG_STATIC is set;
# ThorVG is linked statically into this shared library.
target_compile_definitions(thorvg_jni PRIVATE TVG_STATIC)
target_include_directories(thorvg_jni PRIVATE ${THORVG_INCLUDE_DIR})

if(ANDROID_JNI)
    # The NDK sysroot ships a self-contained jni.h on the default include path;
    # the host JDK's headers are wrong for Android cross-compilation.
elseif(JNI_INCLUDE_DIR)
    target_include_directories(thorvg_jni PRIVATE ${JNI_INCLUDE_DIR})
else()
    find_package(JNI REQUIRED)
    target_include_directories(thorvg_jni PRIVATE ${JNI_INCLUDE_DIRS})
endif()

if(JNI_INCLUDE_DIR_PLATFORM)
    target_include_directories(thorvg_jni PRIVATE ${JNI_INCLUDE_DIR_PLATFORM})
endif()

target_link_libraries(thorvg_jni PRIVATE ${THORVG_LIBRARY})

# ThorVG is a C++ library built with MinGW here; link the runtime statically so
# the DLL extracted from the JNI artifact has no external libstdc++/winpthread
# DLL dependencies.
if(WIN32 AND CMAKE_CXX_COMPILER_ID STREQUAL "GNU")
    target_link_options(thorvg_jni PRIVATE
        # -static makes the MinGW driver link libgcc, libstdc++ and
        # libwinpthread statically; otherwise the extracted DLL needs
        # MinGW runtime DLLs that are not on the JVM's loader path.
        -static
        -static-libgcc
        -static-libstdc++
    )
endif()

set_target_properties(thorvg_jni PROPERTIES OUTPUT_NAME thorvg_jni)
if(WIN32)
    set_target_properties(thorvg_jni PROPERTIES PREFIX "")
endif()
