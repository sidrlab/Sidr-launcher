package com.sidr.launcher.domain.tool

/**
 * Port: the registered tools — a federation of adapters over one vocabulary. Read-only and
 * side-effect free.
 */
interface ToolRegistry {
    fun all(): List<ToolDescriptor>
    fun find(id: ToolId): ToolDescriptor?
}
