package dev.deftu.helditemtweaks.rules

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser

object RuleCodec {
    fun encode(book: RuleBook): String {
        val json = JsonObject()
        json.add("default", encode(book.default))
        json.add("emptyHand", encode(book.emptyHand))
        val categories = JsonObject()
        for ((category, rule) in book.categories) categories.add(category.key, encode(rule))
        json.add("categories", categories)
        val items = JsonObject()
        for ((id, rule) in book.items.toSortedMap()) items.add(id, encode(rule))
        json.add("items", items)
        return json.toString()
    }

    fun decode(text: String): RuleBook {
        if (text.isBlank()) return RuleBook.EMPTY
        val json = runCatching { parse(text) }.getOrNull()?.asObjectOrNull() ?: return RuleBook.EMPTY
        val categories = json.obj("categories")?.entrySet()?.mapNotNull { (key, value) ->
            val category = ItemCategory.byKey(key) ?: return@mapNotNull null
            category to decodeRule(value.asObjectOrNull() ?: return@mapNotNull null)
        }?.toMap().orEmpty()
        val items = json.obj("items")?.entrySet()?.mapNotNull { (id, value) ->
            id to decodeRule(value.asObjectOrNull() ?: return@mapNotNull null)
        }?.toMap().orEmpty()
        return RuleBook(
            json.obj("default")?.let(::decodeRule) ?: Rule.DEFAULT,
            json.obj("emptyHand")?.let(::decodeRule) ?: Rule.DEFAULT,
            categories,
            items,
        )
    }

    fun encode(rule: Rule): JsonObject = JsonObject().apply {
        addProperty("enabled", rule.enabled)
        add("firstPerson", encode(rule.firstPerson))
        addProperty("splitOffhand", rule.splitOffhand)
        add("firstPersonOffhand", encode(rule.firstPersonOffhand))
        add("arm", encode(rule.arm))
        add("armOffhand", encode(rule.armOffhand))
        addProperty("thirdPersonEnabled", rule.thirdPersonEnabled)
        add("thirdPerson", encode(rule.thirdPerson))
        add("thirdPersonOffhand", encode(rule.thirdPersonOffhand))
        addProperty("opacity", rule.opacity)
        addProperty("opacityOffhand", rule.opacityOffhand)
        addProperty("swingSpeed", rule.swingSpeed)
        addProperty("swingSize", rule.swingSize)
        addProperty("hasteSwing", rule.hasteSwing)
        addProperty("equipDrop", rule.equipDrop)
        addProperty("useAnimation", rule.useAnimation)
        addProperty("idleSway", rule.idleSway)
    }

    private fun decodeRule(json: JsonObject): Rule {
        val fallback = Rule.DEFAULT
        return Rule(
            enabled = json.bool("enabled") ?: fallback.enabled,
            firstPerson = json.obj("firstPerson")?.let(::decodeTransform) ?: fallback.firstPerson,
            splitOffhand = json.bool("splitOffhand") ?: fallback.splitOffhand,
            firstPersonOffhand = json.obj("firstPersonOffhand")?.let(::decodeTransform) ?: fallback.firstPersonOffhand,
            arm = json.obj("arm")?.let(::decodeTransform) ?: fallback.arm,
            armOffhand = json.obj("armOffhand")?.let(::decodeTransform) ?: fallback.armOffhand,
            thirdPersonEnabled = json.bool("thirdPersonEnabled") ?: fallback.thirdPersonEnabled,
            thirdPerson = json.obj("thirdPerson")?.let(::decodeTransform) ?: fallback.thirdPerson,
            thirdPersonOffhand = json.obj("thirdPersonOffhand")?.let(::decodeTransform) ?: fallback.thirdPersonOffhand,
            opacity = json.float("opacity") ?: fallback.opacity,
            opacityOffhand = json.float("opacityOffhand") ?: fallback.opacityOffhand,
            swingSpeed = json.float("swingSpeed") ?: fallback.swingSpeed,
            swingSize = json.float("swingSize") ?: fallback.swingSize,
            hasteSwing = json.float("hasteSwing") ?: fallback.hasteSwing,
            equipDrop = json.float("equipDrop") ?: fallback.equipDrop,
            useAnimation = json.float("useAnimation") ?: fallback.useAnimation,
            idleSway = json.float("idleSway") ?: fallback.idleSway,
        )
    }

    fun parseRule(text: String): Rule? {
        val json = runCatching { parse(text.trim()) }.getOrNull()?.asObjectOrNull() ?: return null
        if (!json.has("firstPerson")) return null
        return decodeRule(json)
    }

    private fun encode(transform: Transform): JsonObject = JsonObject().apply {
        addProperty("scaleX", transform.scaleX)
        addProperty("scaleY", transform.scaleY)
        addProperty("scaleZ", transform.scaleZ)
        addProperty("positionX", transform.positionX)
        addProperty("positionY", transform.positionY)
        addProperty("positionZ", transform.positionZ)
        addProperty("rotationX", transform.rotationX)
        addProperty("rotationY", transform.rotationY)
        addProperty("rotationZ", transform.rotationZ)
    }

    private fun decodeTransform(json: JsonObject): Transform {
        val fallback = Transform.IDENTITY
        return Transform(
            json.float("scaleX") ?: fallback.scaleX,
            json.float("scaleY") ?: fallback.scaleY,
            json.float("scaleZ") ?: fallback.scaleZ,
            json.float("positionX") ?: fallback.positionX,
            json.float("positionY") ?: fallback.positionY,
            json.float("positionZ") ?: fallback.positionZ,
            json.float("rotationX") ?: fallback.rotationX,
            json.float("rotationY") ?: fallback.rotationY,
            json.float("rotationZ") ?: fallback.rotationZ,
        )
    }

    // 1.8.9 ships an old Gson without parseString
    @Suppress("DEPRECATION")
    private fun parse(text: String): JsonElement = JsonParser().parse(text)

    private fun JsonElement.asObjectOrNull(): JsonObject? = if (isJsonObject) asJsonObject else null

    private fun JsonObject.obj(key: String): JsonObject? = get(key)?.asObjectOrNull()

    private fun JsonObject.bool(key: String): Boolean? =
        get(key)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isBoolean }?.asBoolean

    private fun JsonObject.float(key: String): Float? =
        get(key)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }?.asFloat?.takeIf { it.isFinite() }
}
