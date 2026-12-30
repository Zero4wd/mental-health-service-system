package com.mentalhealth.app.data.repository

import com.mentalhealth.app.model.*
import com.mentalhealth.app.network.ApiClient
import com.mentalhealth.app.network.ApiResult

class AppointmentRepository {

    suspend fun book(body: AppointmentRequest): ApiResult<Appointment> =
        ApiClient.safeCall { ApiClient.service.appointmentBook(body) }

    suspend fun my(): ApiResult<PageResult<Appointment>> =
        ApiClient.safeCall { ApiClient.service.appointmentMy() }

    suspend fun detail(id: Long): ApiResult<Appointment> =
        ApiClient.safeCall { ApiClient.service.appointmentDetail(id) }

    suspend fun cancel(id: Long, reason: String): ApiResult<Unit> =
        ApiClient.safeCall { ApiClient.service.appointmentCancel(id, reason) }

    /** 可预约咨询师列表。接口不可用时由页面降级为手动填写咨询师 ID。 */
    suspend fun counselors(): ApiResult<List<CounselorInfo>> =
        ApiClient.safeCall { ApiClient.service.counselors() }
}

class ConsultationRepository {

    /** 后端返回分页结构，取 list 即全部咨询记录（默认 size=10） */
    suspend fun my(): ApiResult<PageResult<ConsultationRecord>> =
        ApiClient.safeCall { ApiClient.service.consultationMy() }

    suspend fun detail(id: Long): ApiResult<ConsultationDetail> =
        ApiClient.safeCall { ApiClient.service.consultationDetail(id) }

    suspend fun sendMessage(consultationId: Long, content: String): ApiResult<ConsultationMessage> =
        ApiClient.safeCall { ApiClient.service.consultationMessage(MessageRequest(consultationId, content)) }

    suspend fun messages(consultationId: Long): ApiResult<List<ConsultationMessage>> =
        ApiClient.safeCall { ApiClient.service.consultationMessages(consultationId) }

    suspend fun markRead(consultationId: Long): ApiResult<Unit> =
        ApiClient.safeCall { ApiClient.service.consultationRead(consultationId) }
}

class HelpRepository {

    suspend fun submit(content: String, contact: String, type: Int = 1): ApiResult<Unit> =
        ApiClient.safeCall { ApiClient.service.helpSubmit(HelpSubmitRequest(content, contact, type)) }

    suspend fun my(): ApiResult<List<HelpRequest>> =
        ApiClient.safeCall { ApiClient.service.helpMy() }
}

class ProfileRepository {

    suspend fun archive(): ApiResult<ArchiveInfo> =
        ApiClient.safeCall { ApiClient.service.archiveMine() }

    suspend fun authorizations(): ApiResult<List<DataAuthorization>> =
        ApiClient.safeCall { ApiClient.service.authorizationMy() }

    /** The backend dataType / authorized are both numeric: 1=assessment 2=check-in 3=archive; 0=not authorized 1=authorized */
    suspend fun setAuthorization(counselorId: Long, dataType: Int, authorized: Boolean): ApiResult<Unit> =
        ApiClient.safeCall {
            ApiClient.service.authorizationSet(
                AuthorizationRequest(counselorId, dataType, if (authorized) 1 else 0)
            )
        }
}
