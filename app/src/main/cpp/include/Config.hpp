#pragma once

#include <cstddef>

namespace bsx::config {

inline constexpr int kSlotCount = 3;
inline constexpr std::size_t kMaxAssetIdLength = 96;

// These slots belong to BSX's local catalogue only.
// They are not Blood Strike asset IDs and are never applied to the game.
enum class CosmeticSlot : int {
    Character = 0,
    BackAccessory = 1,
    MeleeWeapon = 2
};

} // namespace bsx::config
