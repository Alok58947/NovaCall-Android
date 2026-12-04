package com.novacall.app.domain.model

import android.os.Parcelable
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import kotlinx.serialization.Serializable

/**
 * Contact model - represents a contact in the contacts list
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Serializable
data class Contact(
    @JsonProperty("id") val id: String = "",
    @JsonProperty("display_name") val displayName: String = "",
    @JsonProperty("photo_uri") val photoUri: String = "",
    @JsonProperty("phone_numbers") val phoneNumbers: List<String> = emptyList(),
    @JsonProperty("emails") val emails: List<String> = emptyList(),
    @JsonProperty("address") val address: String = "",
    @JsonProperty("organization") val organization: String = "",
    @JsonProperty("job_title") val jobTitle: String = "",
    @JsonProperty("avorite") val isFavorite: Boolean = false,
    @JsonProperty("created_at") val createdAt: Long = 0,
    @JsonProperty("updated_at") val updatedAt: Long = 0
) : Parcelable {

    companion object {
        @JsonIgnoreProperties(ignoreUnknown = true)
        @Serializable
        fun fromAndroidContact(
            id: String,
            displayName: String,
            photoUri: String,
            phoneNumbers: List<String>,
            isFavorite: Boolean = false
        ): Contact {
            return Contact(
                id = id,
                displayName = displayName,
                photoUri = photoUri,
                phoneNumbers = phoneNumbers,
                isFavorite = isFavorite
            )
        }
    }

    override fun describeContents(): Int = 0

    override fun writeToParcel(parcel: android.os.Parcel, flags: Int) {
        parcel.writeString(id)
        parcel.writeString(displayName)
        parcel.writeString(photoUri)
        parcel.writeString(phoneNumbers.joinToString(","))
        parcel.writeString(emails.joinToString(","))
        parcel.writeString(address)
        parcel.writeString(organization)
        parcel.writeString(jobTitle)
        parcel.writeBoolean(isFavorite)
        parcel.writeLong(createdAt)
        parcel.writeLong(updatedAt)
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Serializable
    CREATOR: android.os.Parcelable.Creator<Contact> = object : android.os.Parcelable.Creator<Contact> {
        override fun createFromParcel(parcel: android.os.Parcel): Contact {
            return Contact(
                id = parcel.readString() ?: "",
                displayName = parcel.readString() ?: "",
                photoUri = parcel.readString() ?: "",
                phoneNumbers = parcel.readString()?.split(",")?.filter { it.isNotEmpty() }?.toList() ?: emptyList(),
                emails = parcel.readString()?.split(",")?.filter { it.isNotEmpty() }?.toList() ?: emptyList(),
                address = parcel.readString() ?: "",
                organization = parcel.readString() ?: "",
                jobTitle = parcel.readString() ?: "",
                isFavorite = parcel.readBoolean(),
                createdAt = parcel.readLong() ?: 0,
                updatedAt = parcel.readLong() ?: 0
            )
        }

        override fun newArray(size: Int): Array<Contact?> {
            return arrayOfNullOf<Contact>::class.java
        }
    }
}