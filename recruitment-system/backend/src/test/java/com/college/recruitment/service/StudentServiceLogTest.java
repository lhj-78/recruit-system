package com.college.recruitment.service;

import com.college.recruitment.common.UserContext;
import com.college.recruitment.entity.Application;
import com.college.recruitment.entity.Offer;
import com.college.recruitment.mapper.ApplicationMapper;
import com.college.recruitment.mapper.InterviewMapper;
import com.college.recruitment.mapper.JobMapper;
import com.college.recruitment.mapper.OfferMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class StudentServiceLogTest {

    @Mock private ApplicationMapper applicationMapper;
    @Mock private InterviewMapper interviewMapper;
    @Mock private OfferMapper offerMapper;
    @Mock private JobMapper jobMapper;
    @Mock private ApplicationStatusLogService applicationStatusLogService;
    @Mock private OperationLogService operationLogService;

    @InjectMocks private StudentService studentService;

    @AfterEach
    void tearDown() {
        UserContext.clear();
    }

    @Test
    @DisplayName("接受 Offer 时投递状态流转到 hired 并记录日志")
    void acceptOffer_shouldRecordLogs() {
        Offer offer = new Offer();
        offer.setId(7L);
        offer.setApplicationId(5L);
        offer.setStatus("pending");
        when(offerMapper.selectById(7L)).thenReturn(offer);

        Application app = new Application();
        app.setId(5L);
        app.setJobseekerId(2L);
        app.setStatus("interview");
        app.setJobTitle("Java 工程师");
        when(applicationMapper.selectById(5L)).thenReturn(app);

        UserContext.set(2L, "jobseeker");
        Offer result = studentService.acceptOffer(7L, true);

        assertEquals("accepted", result.getStatus());
        assertNotNull(result.getRespondAt());
        assertEquals("hired", app.getStatus());
        verify(applicationStatusLogService).record(eq(5L), eq("interview"), eq("hired"), eq("求职者接受 Offer"));
        verify(operationLogService).record(eq("application"), eq("update"), eq(5L), eq("接受 Offer"));
    }
}
