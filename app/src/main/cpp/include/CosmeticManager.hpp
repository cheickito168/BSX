#pragma once

#include "Config.hpp"

#include <array>
#include <mutex>
#include <string>

namespace bsx {

struct CosmeticSelection {
    bool enabled{false};
    std::string assetId;
};

class CosmeticManager final {
public:
    bool set(config::CosmeticSlot slot, bool enabled, std::string assetId);
    CosmeticSelection get(config::CosmeticSlot slot) const;
    static bool isValidAssetId(const std::string& assetId);

private:
    static bool isValidSlot(config::CosmeticSlot slot);

    mutable std::mutex mutex_;
    std::array<CosmeticSelection, config::kSlotCount> selections_{};
};

} // namespace bsx
