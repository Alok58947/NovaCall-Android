package com.novacall.app.domain.model

import android.os.Parcelable
import com.fasterxml.jackson.annotation.JsonIgnoreProperties
import com.fasterxml.jackson.annotation.JsonProperty
import kotlinx.serialization.Serializable

/**
 * Call record model - represents a call in call history
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Serializable
data class CallRecord(
    @JsonProperty("id") val id: String = "",
    @JsonProperty("type") val callType: String = "missed",
    @JsonProperty("number") val phoneNumber: String = "",
    @JsonProperty("name") val contactName: String = "",
    @JsonProperty("duration") val duration: Long = 0,
    @JsonProperty("date") val date: Long = 0,
    @JsonProperty("type_display") val callTypeDisplay: String = "Missed",
    @JsonProperty("sim_slot") val simSlot: Int = 0,
    @JsonProperty("record_type") val recordType: String = "calllog",
    @JsonProperty("annotations") val annotations: String = ""
) : Parcelable {

    companion object {
        @JsonIgnoreProperties(ignoreUnknown = true)
        @Serializable
        fun fromSimCall(
            phoneNumber: String,
            contactName: String = "",
            duration: Long = 0,
            simSlot: Int = 0,
            callType: String = "outgoing"
        ): CallRecord {
            return CallRecord(
                id = java.util.UUID.randomUUID().toString(),
                type = callType,
                number = phoneNumber,
                name = contactName,
                duration = duration,
                date = System.currentTimeMillis(),
                callTypeDisplay = when (callType) {
                    "outgoing" -> "Outgoing"
                    "incoming" -> "Incoming"
                    "missed" -> "Missed"
                    else -> callType
                },
                simSlot = simSlot,
                recordType = "sim_call"
            )
        }

        @JsonIgnoreProperties(ignoreUnknown = true)
        @Serializable
        fun fromInternetCall(
            userId: String,
            phoneNumber: String,
            contactName: String = "",
            duration: Long = 0
        ): CallRecord {
            return CallRecord(
                id = java.util.UUID.randomUUID().toString(),
                type = "internet",
                number = phoneNumber,
                name = contactName,
                duration = duration,
                date = System.currentTimeMillis(),
                callTypeDisplay = "Internet Call",
                recordType = "webrtc_call"
            )
        }
    }

    override fun describeContents(): Int = 0

    override fun writeToParcel(parcel: android.os.Parcel, flags: Int) {
        parcel.writeString(id)
        parcel.writeString(phoneNumber)
        parcel.writeString(contactName)
        parcel.writeLong(duration)
        parcel.writeLong(date)
        parcel.writeString(callTypeDisplay)
        parcel.writeInt(simSlot)
        parcel.writeString(recordType)
        parcel.writeString(annotations)
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Serializable
    CREATOR: android.os.Parcelable.Creator<CallRecord> = object : android.os.Parcelable.Creator<CallRecord> {
        override fun createFromParcel(parcel: android.os.Parcel): CallRecord {
            return CallRecord(
                id = parcel.readString() ?: "",
                phoneNumber = parcel.readString() ?: "",
                contactName = parcel.readString() ?: "",
                duration = parcel.readLong() ?: 0,
                date = parcel.readLong() ?: 0,
                callTypeDisplay = parcel.readString() ?: "Missed",
                simSlot = parcel.readInt() ?: 0,
                recordType = parcel.readString() ?: "calllog",
                annotations = parcel.readString() ?: ""
            )
        }

        override fun newArray(size: Int): Array<CallRecord?> {
            return arrayOfNullOf<CallRecord>::class.java
        }
    }
}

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
        parcel.writeBooleanFavorite(isFavorite)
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

/**
 * User model - for authentication and profile
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Serializable
data class User(
    @JsonProperty("id") val id: String = "",
    @JsonProperty("username") val username: String = "",
    @JsonProperty("email") val email: String = "",
    @JsonProperty("phone_number") val phoneNumber: String = "",
    @JsonProperty("created_at") val createdAt: Long = 0,
    @JsonProperty("updated_at") val updatedAt: Long = 0,
    @JsonProperty("is_online") val isOnline: Boolean = false,
    @JsonProperty("profile_image_url") val profileImageUrl: String = ""
) : Parcelable {

    override fun describeContents(): Int = 0

    override fun writeToParcel(parcel: android.os.Parcel, flags: Int) {
        parcel.writeString(id)
        parcel.writeString(username)
        parcel.writeString(email)
        parcel.writeString(phoneNumber)
        parcel.writeLong(createdAt)
        parcel.writeLong(updatedAt)
        parcel.writeBooleanFavorite(isOnline) // reuse boolean slot
        parcel.writeString(profileImageUrl)
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    @Serializable
    CREATOR: android.os.Parcelable.Creator<User> = object : android.os.Parcelable.Creator<User> {
        override fun createFromParcel(parcel: android.os.Parcel): User {
            return User(
                id = parcel.readString() ?: "",
                username = parcel.readString() ?: "",
                email = parcel.readString() ?: "",
                phoneNumber = parcel.readString() ?: "",
                createdAt = parcel.readLong() ?: 0,
                updatedAt = parcel.readLong() ?: 0,
                isOnline = parcel.readBoolean(),
                profileImageUrl = parcel.readString() ?: ""
            )
        }

        override fun newArray(size: Int): Array<User?> {
            return arrayOfNullOf<User>::class.java
        }
    }
}