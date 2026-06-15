package com.pgmanagement.dto;

/** Live unread counts pushed to a user so sidebar badges update without polling. */
public record BadgeCounts(long notifications, long messages) {}
