#include "CosmeticManager.hpp"

#include <utility>

namespace bsx {

bool CosmeticManager::isValidSlot(config::CosmeticSlot slot) {
    const auto value = static_cast<int>(slot);
    return value >= 0 && value < config::kSlotCount;
}

bool CosmeticManager::isValidAssetId(const std::string& assetId) {
    if (assetId.size() > config::kMaxAssetIdLength) {
        return false;
    }

    for (const unsigned char character : assetId) {
        const bool allowed =
            (character >= 'a' && character <= 'z') ||
            (character >= 'A' && character <= 'Z') ||
            (character >= '0' && character <= '9') ||
            character == '_' || character == '-' ||
            character == '.' || character == ':';

        if (!allowed) {
            return false;
        }
    }

    return true;
}

bool CosmeticManager::set(
    config::CosmeticSlot slot,
    bool enabled,
    std::string assetId
) {
    if (!isValidSlot(slot) || !isValidAssetId(assetId)) {
        return false;
    }

    if (enabled && assetId.empty()) {
        return false;
    }

    const auto index = static_cast<std::size_t>(slot);
    std::lock_guard<std::mutex> lock(mutex_);
    selections_[index] = CosmeticSelection{enabled, std::move(assetId)};
    return true;
}

CosmeticSelection CosmeticManager::get(config::CosmeticSlot slot) const {
    if (!isValidSlot(slot)) {
        return {};
    }

    const auto index = static_cast<std::size_t>(slot);
    std::lock_guard<std::mutex> lock(mutex_);
    return selections_[index];
}

} // namespace bsx
