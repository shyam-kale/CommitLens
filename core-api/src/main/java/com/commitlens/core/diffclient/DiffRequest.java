package com.commitlens.core.diffclient;

public record DiffRequest(String filePath, String oldContent, String newContent, String changeType) {
}
