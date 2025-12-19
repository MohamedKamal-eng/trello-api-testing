package com.trello.api.utils;

import io.qameta.allure.Attachment;

public class AllureAttachments {

    @Attachment(value = "Custom Info", type = "text/plain")
    public static String attachText(String text) {
        return text;
    }

    @Attachment(value = "Raw Response", type = "text/plain")
    public static String attachResponse(String responseBody) {
        return responseBody;
    }
}