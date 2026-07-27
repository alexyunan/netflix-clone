package com.netflix.contentservice.model;

/**
 * Tracks the status of a video processing lifecycle.
 * <p>
 * FLOW: PENDING -> UPLOADED -> ENCODING -> ENCODED -> READY -> FAILED
 */
public enum VideoStatus {
    PENDING, // movie added but not yet uploaded
    UPLOADED, // raw video uploaded to S3
    ENCODING, // FFmpeg encoding in progress
    ENCODED, // FFmpeg encoding complete
    READY, // HLS playlist ready - can be streamed
    FAILED, // Encoding failed
}
