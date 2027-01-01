package com.example.ecommerce.ui.product

import com.example.ecommerce.data.model.Property
import kotlinx.coroutines.flow.map

/** Properties under one heading. The title is empty for properties before the first heading. */
data class PropertyGroup(val title: String, val properties: List<Property>)

/** The server sends one list in which a property without a value is a heading. */
fun List<Property>.toGroups(): List<PropertyGroup> {
    val groups = linkedMapOf<String, MutableList<Property>>()
    var heading = ""
    forEach { property ->
        if (property.value.isBlank()) {
            heading = property.title.trim()
        } else {
            groups.getOrPut(heading) { mutableListOf() } += property
        }
    }
    return groups.map { (title, properties) -> PropertyGroup(title, properties) }
}

/** One line of the comparison. A null value means the product does not have the property. */
data class ComparedProperty(val title: String, val first: String?, val second: String?)

data class ComparedGroup(val title: String, val properties: List<ComparedProperty>)

/** Puts the properties with the same title next to each other. */
fun compareProperties(first: List<Property>, second: List<Property>): List<ComparedGroup> {
    val firstGroups = first.toGroups().associateBy { it.title }
    val secondGroups = second.toGroups().associateBy { it.title }
    return (firstGroups.keys + secondGroups.keys).map { title ->
        val firstValues = firstGroups[title].values()
        val secondValues = secondGroups[title].values()
        ComparedGroup(
            title,
            (firstValues.keys + secondValues.keys).map { ComparedProperty(it, firstValues[it], secondValues[it]) },
        )
    }
}

private fun PropertyGroup?.values(): Map<String, String> = this?.properties.orEmpty()
    .groupBy({ it.title.trim() }, { it.value })
    .mapValues { (_, values) -> values.joinToString("\n") }
