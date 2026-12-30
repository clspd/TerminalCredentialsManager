#include <unistd.h>
#include <sys/stat.h>
#include <sys/types.h>
#include <cerrno>
#include <set>
#include <string>
#include <filesystem>
#include "cm_config.h"
using namespace std;
using PCSTR = const char*;
inline bool E_FAILED(int result) { return result != 0; }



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



