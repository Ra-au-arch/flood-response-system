package com.floodresponse.citizen.network.dto;

public class SmsFallbackRequestDto {
    private String rawSms;
    private String senderPhone;

    public SmsFallbackRequestDto() {}

    public SmsFallbackRequestDto(String rawSms, String senderPhone) {
        this.rawSms = rawSms;
        this.senderPhone = senderPhone;
    }

    public String getRawSms() {
        return rawSms;
    }

    public void setRawSms(String rawSms) {
        this.rawSms = rawSms;
    }

    public String getSenderPhone() {
        return senderPhone;
    }

    public void setSenderPhone(String senderPhone) {
        this.senderPhone = senderPhone;
    }
}
