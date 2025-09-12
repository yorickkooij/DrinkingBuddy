package com.example.drinkingbuddy.shared.models

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.descriptors.buildClassSerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import java.time.Instant

object InstantSerializer : KSerializer<Instant> {
    override val descriptor: SerialDescriptor = buildClassSerialDescriptor("Instant")

    override fun serialize(encoder: Encoder, value: Instant) {
        encoder.encodeString(value.toString()) // Serializing as an ISO-8601 string
    }

    override fun deserialize(decoder: Decoder): Instant {
        val string = decoder.decodeString()
        return Instant.parse(string) // Deserializing from an ISO-8601 string
    }
}