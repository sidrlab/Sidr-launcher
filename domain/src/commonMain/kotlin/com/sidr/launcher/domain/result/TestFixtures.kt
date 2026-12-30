package com.sidr.launcher.domain.result

// Test fixtures for OperationResult. They live in the main source set beside the result types.

fun <T> fakeSuccess(value: T): OperationResult<T> = OperationResult.Success(value)

fun fakeFailure(error: OperationError): OperationResult<Nothing> = OperationResult.Failure(error)
