#pragma once
#ifndef TERMINAL_CREDENTIALS_MANAGER_SHAREDUTIL_H
#define TERMINAL_CREDENTIALS_MANAGER_SHAREDUTIL_H
#include <functional>

class RAIIHelper {
protected:
    using cb_t = std::function<void()>;
    cb_t cb;
public:
    RAIIHelper(cb_t cb): cb(std::move(cb)) {}
    ~RAIIHelper() {
        if (cb) cb();
    }
    RAIIHelper(const RAIIHelper&) = delete;
    RAIIHelper& operator=(const RAIIHelper&) = delete;
};
using PCSTR = const char*;
#define LOAD_STR_PARAM(name) \
PCSTR name = env->GetStringUTFChars(_ ## name, nullptr); \
if (!name) return ENOMEM; \
RAIIHelper _strRemover_ ## name ([env, name, _ ## name] { env->ReleaseStringUTFChars(_ ## name, name); })
inline bool E_FAILED(int result) { return result != 0; }


#endif //TERMINAL_CREDENTIALS_MANAGER_SHAREDUTIL_H
