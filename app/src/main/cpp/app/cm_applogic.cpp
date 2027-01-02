#include <unistd.h>
#include <sys/stat.h>
#include <sys/types.h>
#include <sys/wait.h>
#include <cerrno>
#include <set>
#include <string>
#include <filesystem>
#include <jni.h>
#include "cm_config.h"
#include "sharedutil.h"
using namespace std;


int SetupDataDirectoryStructure(PCSTR lpszDataDirectory) {
    struct stat buf{};

    filesystem::path dataDir(lpszDataDirectory);

    int err = 0;
    set<string> deprecated_paths;
    auto InitDir = [&err, &buf, &deprecated_paths] (const filesystem::path& path) -> bool {
        if (deprecated_paths.count(path)) return true;
        if (E_FAILED(stat(path.c_str(), &buf))) {
            if (errno != ENOENT) { err = errno; return false; }
            if (E_FAILED(mkdir(path.c_str(), 0700))) { err = errno; return false; }
        }
        else if (!S_ISDIR(buf.st_mode)) { err = EIO; return false; }
        return true;
    };

    filesystem::path appDataDir = dataDir / APP_DATA_DIR_VER;
    if (!InitDir(appDataDir)) return err;

    if (!InitDir(appDataDir / RECYCLE_BIN_NAME)) return err;
    if (!InitDir(appDataDir / TEMP_HIDDEN_DATA)) return err;
    if (!InitDir(appDataDir / USER_BACKUPS_DIR)) return err;
    if (!InitDir(appDataDir / APP_RUN_FLAG_DIR)) return err;
    if (!InitDir(appDataDir / VENDORS_FILE_DIR)) return err;

    return 0;
}


extern "C"
JNIEXPORT jint JNICALL
Java_app_AppLogic_MainAppLogic_MyCredentialsManager_MyNative_DataDestroyer_DestroyAllData(
        JNIEnv *env, jclass clazz, jstring _data_folder) {
    LOAD_STR_PARAM(data_folder);
    if (!data_folder[0]) return 1;
    auto value = fork();
    if (value < 0) {
        if (errno) return errno;
        return 1;
    }
    if (value == 0) {
        execl("/system/bin/sh", "/system/bin/sh", "-c", ("rm -fr -- \""s + data_folder + "\"/{*,.*}").c_str(), nullptr);
        _exit(126);
    }
    int status = 1;
    if (waitpid(value, &status, 0) == -1) return errno;
    if (!WIFEXITED(status)) return EBUSY;
    if (WEXITSTATUS(status) == 126) return ENOEXEC;
    return 0;
}


