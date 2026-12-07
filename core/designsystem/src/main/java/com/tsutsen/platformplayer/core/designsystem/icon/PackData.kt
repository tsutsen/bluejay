package com.tsutsen.platformplayer.core.designsystem.icon

/** One SVG path inside a stroke icon pack. Widths are in viewport units. */
internal data class PackPath(
    val data: String,
    val fill: Boolean = false,
    val stroke: Boolean = false,
    val strokeWidth: Float = 0f,
)

/** A generated pack: viewport size, stock stroke width and icon paths. */
internal data class PackData(
    val viewport: Float,
    val defaultStroke: Float,
    val icons: Map<String, List<PackPath>>,
)

internal val LucidePackData: PackData =
    PackData(
        viewport = 24f,
        defaultStroke = 2f,
        icons =
            mapOf(
                "Add" to
                    listOf(
                        PackPath("M 5.0,12.0 L 19.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 12.0,5.0 L 12.0,19.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "ArrowBack" to
                    listOf(
                        PackPath("M 12.0,19.0 L 5.0,12.0 L 12.0,5.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 19.0,12.0 L 5.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "ArrowDropDown" to
                    listOf(
                        PackPath("M 6.0,9.0 L 12.0,15.0 L 18.0,9.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "AutoDelete" to
                    listOf(
                        PackPath("M 10.0,11.0 L 10.0,17.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.0,11.0 L 14.0,17.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 19.0,6.0 L 19.0,20.0 A 2.0,2.0 0.0 0,1 17.0,22.0 L 7.0,22.0 A 2.0,2.0 0.0 0,1 5.0,20.0 L 5.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.0,6.0 L 21.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,6.0 L 8.0,4.0 A 2.0,2.0 0.0 0,1 10.0,2.0 L 14.0,2.0 A 2.0,2.0 0.0 0,1 16.0,4.0 L 16.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Backup" to
                    listOf(
                        PackPath("M 12.0,13.0 L 12.0,21.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 5.0,16.75 A 7.0,7.0 0.0 1,1 15.71,9.0 L 17.5,9.0 A 4.5,4.5 0.0 0,1 19.0,17.742", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 9.0,16.0 L 12.0,13.0 L 15.0,16.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "BorderStyle" to
                    listOf(
                        PackPath("M 5.0,3.0 A 2.0,2.0 0.0 0,0 3.0,5.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 19.0,3.0 A 2.0,2.0 0.0 0,1 21.0,5.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 21.0,19.0 A 2.0,2.0 0.0 0,1 19.0,21.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 5.0,21.0 A 2.0,2.0 0.0 0,1 3.0,19.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 9.0,3.0 L 10.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 9.0,21.0 L 10.0,21.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.0,3.0 L 15.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.0,21.0 L 15.0,21.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.0,9.0 L 3.0,10.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 21.0,9.0 L 21.0,10.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.0,14.0 L 3.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 21.0,14.0 L 21.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Brightness7" to
                    listOf(
                        PackPath("M 12.0,2.0 L 12.0,4.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 12.0,20.0 L 12.0,22.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 4.93,4.93 L 6.34,6.34", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 17.66,17.66 L 19.07,19.07", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,12.0 L 4.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 20.0,12.0 L 22.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 6.34,17.66 L 4.93,19.07", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 19.07,4.93 L 17.66,6.34", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,12.0 A 4.0,4.0 0.0 1,0 16.0,12.0 A 4.0,4.0 0.0 1,0 8.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "BrightnessAuto" to
                    listOf(
                        PackPath("M 12.0,3.0 L 12.0,4.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 12.0,20.0 L 12.0,21.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.0,12.0 L 4.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 20.0,12.0 L 21.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 18.364,5.636 L 17.657,6.343", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 6.343,17.657 L 5.636,18.364", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 5.636,5.636 L 6.343,6.343", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 17.657,17.657 L 18.364,18.364", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,12.0 A 4.0,4.0 0.0 1,0 16.0,12.0 A 4.0,4.0 0.0 1,0 8.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "BrightnessHigh" to
                    listOf(
                        PackPath("M 12.0,2.0 L 12.0,4.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 12.0,20.0 L 12.0,22.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 4.93,4.93 L 6.34,6.34", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 17.66,17.66 L 19.07,19.07", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,12.0 L 4.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 20.0,12.0 L 22.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 6.34,17.66 L 4.93,19.07", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 19.07,4.93 L 17.66,6.34", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,12.0 A 4.0,4.0 0.0 1,0 16.0,12.0 A 4.0,4.0 0.0 1,0 8.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Chat" to
                    listOf(
                        PackPath("M 2.992,16.342 A 2.0,2.0 0.0 0,1 3.086,17.509 L 2.021,20.799 A 1.0,1.0 0.0 0,0 3.2569999999999997,21.967 L 6.67,20.968999999999998 A 2.0,2.0 0.0 0,1 7.769,21.060999999999996 A 10.0,10.0 0.0 1,0 2.992,16.341999999999995", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Check" to
                    listOf(
                        PackPath("M 20.0,6.0 L 9.0,17.0 L 4.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "CheckCircle" to
                    listOf(
                        PackPath("M 16.0,9.0 L 10.5,14.5 L 8.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,12.0 A 10.0,10.0 0.0 1,0 22.0,12.0 A 10.0,10.0 0.0 1,0 2.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "ChevronLeft" to
                    listOf(
                        PackPath("M 15.0,18.0 L 9.0,12.0 L 15.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "ChevronRight" to
                    listOf(
                        PackPath("M 9.0,18.0 L 15.0,12.0 L 9.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Close" to
                    listOf(
                        PackPath("M 18.0,6.0 L 6.0,18.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 6.0,6.0 L 18.0,18.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "ClosedCaption" to
                    listOf(
                        PackPath("M 7.0,15.0 L 11.0,15.0 M 15.0,15.0 L 17.0,15.0 M 7.0,11.0 L 9.0,11.0 M 13.0,11.0 L 17.0,11.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 5.0,5.0 L 19.0,5.0 A 2.0,2.0 0.0 0,1 21.0,7.0 L 21.0,17.0 A 2.0,2.0 0.0 0,1 19.0,19.0 L 5.0,19.0 A 2.0,2.0 0.0 0,1 3.0,17.0 L 3.0,7.0 A 2.0,2.0 0.0 0,1 5.0,5.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Code" to
                    listOf(
                        PackPath("M 16.0,18.0 L 22.0,12.0 L 16.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,6.0 L 2.0,12.0 L 8.0,18.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Contrast" to
                    listOf(
                        PackPath("M 12.0,18.0 A 6.0,6.0 0.0 0,0 12.0,6.0 L 12.0,18.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,12.0 A 10.0,10.0 0.0 1,0 22.0,12.0 A 10.0,10.0 0.0 1,0 2.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Copyright" to
                    listOf(
                        PackPath("M 10.0,9.3 A 2.8,2.8 0.0 0,0 6.5,10.3 A 3.1,3.1 0.0 0,0 6.5,13.700000000000001 A 2.7,2.7 0.0 0,0 10.0,14.700000000000001", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 17.0,9.3 A 2.8,2.8 0.0 0,0 13.5,10.3 A 3.1,3.1 0.0 0,0 13.5,13.700000000000001 A 2.7,2.7 0.0 0,0 17.0,14.700000000000001", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,12.0 A 10.0,10.0 0.0 1,0 22.0,12.0 A 10.0,10.0 0.0 1,0 2.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Dashboard" to
                    listOf(
                        PackPath("M 4.0,3.0 L 9.0,3.0 A 1.0,1.0 0.0 0,1 10.0,4.0 L 10.0,11.0 A 1.0,1.0 0.0 0,1 9.0,12.0 L 4.0,12.0 A 1.0,1.0 0.0 0,1 3.0,11.0 L 3.0,4.0 A 1.0,1.0 0.0 0,1 4.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 15.0,3.0 L 20.0,3.0 A 1.0,1.0 0.0 0,1 21.0,4.0 L 21.0,7.0 A 1.0,1.0 0.0 0,1 20.0,8.0 L 15.0,8.0 A 1.0,1.0 0.0 0,1 14.0,7.0 L 14.0,4.0 A 1.0,1.0 0.0 0,1 15.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 15.0,12.0 L 20.0,12.0 A 1.0,1.0 0.0 0,1 21.0,13.0 L 21.0,20.0 A 1.0,1.0 0.0 0,1 20.0,21.0 L 15.0,21.0 A 1.0,1.0 0.0 0,1 14.0,20.0 L 14.0,13.0 A 1.0,1.0 0.0 0,1 15.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 4.0,16.0 L 9.0,16.0 A 1.0,1.0 0.0 0,1 10.0,17.0 L 10.0,20.0 A 1.0,1.0 0.0 0,1 9.0,21.0 L 4.0,21.0 A 1.0,1.0 0.0 0,1 3.0,20.0 L 3.0,17.0 A 1.0,1.0 0.0 0,1 4.0,16.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Delete" to
                    listOf(
                        PackPath("M 10.0,11.0 L 10.0,17.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.0,11.0 L 14.0,17.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 19.0,6.0 L 19.0,20.0 A 2.0,2.0 0.0 0,1 17.0,22.0 L 7.0,22.0 A 2.0,2.0 0.0 0,1 5.0,20.0 L 5.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.0,6.0 L 21.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,6.0 L 8.0,4.0 A 2.0,2.0 0.0 0,1 10.0,2.0 L 14.0,2.0 A 2.0,2.0 0.0 0,1 16.0,4.0 L 16.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "DeleteSweep" to
                    listOf(
                        PackPath("M 10.0,11.0 L 10.0,17.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.0,11.0 L 14.0,17.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 19.0,6.0 L 19.0,20.0 A 2.0,2.0 0.0 0,1 17.0,22.0 L 7.0,22.0 A 2.0,2.0 0.0 0,1 5.0,20.0 L 5.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.0,6.0 L 21.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,6.0 L 8.0,4.0 A 2.0,2.0 0.0 0,1 10.0,2.0 L 14.0,2.0 A 2.0,2.0 0.0 0,1 16.0,4.0 L 16.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "DoneAll" to
                    listOf(
                        PackPath("M 18.0,6.0 L 7.0,17.0 L 2.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 22.0,10.0 L 14.5,17.5 L 13.0,16.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Download" to
                    listOf(
                        PackPath("M 12.0,15.0 L 12.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 21.0,15.0 L 21.0,19.0 A 2.0,2.0 0.0 0,1 19.0,21.0 L 5.0,21.0 A 2.0,2.0 0.0 0,1 3.0,19.0 L 3.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 7.0,10.0 L 12.0,15.0 L 17.0,10.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "DragIndicator" to
                    listOf(
                        PackPath("M 8.0,12.0 A 1.0,1.0 0.0 1,0 10.0,12.0 A 1.0,1.0 0.0 1,0 8.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,5.0 A 1.0,1.0 0.0 1,0 10.0,5.0 A 1.0,1.0 0.0 1,0 8.0,5.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,19.0 A 1.0,1.0 0.0 1,0 10.0,19.0 A 1.0,1.0 0.0 1,0 8.0,19.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.0,12.0 A 1.0,1.0 0.0 1,0 16.0,12.0 A 1.0,1.0 0.0 1,0 14.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.0,5.0 A 1.0,1.0 0.0 1,0 16.0,5.0 A 1.0,1.0 0.0 1,0 14.0,5.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.0,19.0 A 1.0,1.0 0.0 1,0 16.0,19.0 A 1.0,1.0 0.0 1,0 14.0,19.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "ExpandLess" to
                    listOf(
                        PackPath("M 18.0,15.0 L 12.0,9.0 L 6.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "ExpandMore" to
                    listOf(
                        PackPath("M 6.0,9.0 L 12.0,15.0 L 18.0,9.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Extension" to
                    listOf(
                        PackPath("M 15.39,4.39 A 1.0,1.0 0.0 0,0 17.07,3.9159999999999995 A 2.5,2.5 0.0 1,1 20.084,6.930999999999999 A 1.0,1.0 0.0 0,0 19.61,8.610999999999999 L 21.293,10.293 A 2.414,2.414 0.0 0,1 21.293,13.706999999999999 L 19.61,15.39 A 1.0,1.0 0.0 0,1 17.93,14.916 A 2.5,2.5 0.0 1,0 14.916,17.931 A 1.0,1.0 0.0 0,1 15.39,19.611 L 13.707,21.293 A 2.414,2.414 0.0 0,1 10.293000000000001,21.293 L 8.61,19.61 A 1.0,1.0 0.0 0,0 6.93,20.084 A 2.5,2.5 0.0 1,1 3.916,17.069 A 1.0,1.0 0.0 0,0 4.39,15.389 L 2.707,13.706999999999999 A 2.414,2.414 0.0 0,1 2.707,10.293 L 4.39,8.61 A 1.0,1.0 0.0 0,1 6.069999999999999,9.084 A 2.5,2.5 0.0 1,0 9.084,6.068999999999999 A 1.0,1.0 0.0 0,1 8.61,4.388999999999999 L 10.293,2.7069999999999994 A 2.414,2.414 0.0 0,1 13.706999999999999,2.7069999999999994 L 15.39,4.39", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "FastForward" to
                    listOf(
                        PackPath("M 12.0,6.0 A 2.0,2.0 0.0 0,1 15.414,4.586 L 21.414,10.586 A 2.0,2.0 0.0 0,1 21.414,13.414 L 15.414000000000001,19.414 A 2.0,2.0 0.0 0,1 12.0,18.0 L 12.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,6.0 A 2.0,2.0 0.0 0,1 5.414,4.586 L 11.414,10.586 A 2.0,2.0 0.0 0,1 11.414,13.414 L 5.414,19.414 A 2.0,2.0 0.0 0,1 2.0,18.0 L 2.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "FastRewind" to
                    listOf(
                        PackPath("M 12.0,6.0 A 2.0,2.0 0.0 0,0 8.586,4.586 L 2.5860000000000003,10.586 A 2.0,2.0 0.0 0,0 2.5860000000000003,13.414 L 8.586,19.414 A 2.0,2.0 0.0 0,0 12.0,18.0 L 12.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 22.0,6.0 A 2.0,2.0 0.0 0,0 18.586,4.586 L 12.585999999999999,10.586 A 2.0,2.0 0.0 0,0 12.585999999999999,13.414 L 18.586,19.414 A 2.0,2.0 0.0 0,0 22.0,18.0 L 22.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "FormatSize" to
                    listOf(
                        PackPath("M 12.0,4.0 L 12.0,20.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 4.0,7.0 L 4.0,5.0 A 1.0,1.0 0.0 0,1 5.0,4.0 L 19.0,4.0 A 1.0,1.0 0.0 0,1 20.0,5.0 L 20.0,7.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 9.0,20.0 L 15.0,20.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Forward10" to
                    listOf(
                        PackPath("M 12.0,6.0 A 2.0,2.0 0.0 0,1 15.414,4.586 L 21.414,10.586 A 2.0,2.0 0.0 0,1 21.414,13.414 L 15.414000000000001,19.414 A 2.0,2.0 0.0 0,1 12.0,18.0 L 12.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,6.0 A 2.0,2.0 0.0 0,1 5.414,4.586 L 11.414,10.586 A 2.0,2.0 0.0 0,1 11.414,13.414 L 5.414,19.414 A 2.0,2.0 0.0 0,1 2.0,18.0 L 2.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Forward30" to
                    listOf(
                        PackPath("M 12.0,6.0 A 2.0,2.0 0.0 0,1 15.414,4.586 L 21.414,10.586 A 2.0,2.0 0.0 0,1 21.414,13.414 L 15.414000000000001,19.414 A 2.0,2.0 0.0 0,1 12.0,18.0 L 12.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,6.0 A 2.0,2.0 0.0 0,1 5.414,4.586 L 11.414,10.586 A 2.0,2.0 0.0 0,1 11.414,13.414 L 5.414,19.414 A 2.0,2.0 0.0 0,1 2.0,18.0 L 2.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Fullscreen" to
                    listOf(
                        PackPath("M 8.0,3.0 L 5.0,3.0 A 2.0,2.0 0.0 0,0 3.0,5.0 L 3.0,8.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 21.0,8.0 L 21.0,5.0 A 2.0,2.0 0.0 0,0 19.0,3.0 L 16.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.0,16.0 L 3.0,19.0 A 2.0,2.0 0.0 0,0 5.0,21.0 L 8.0,21.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 16.0,21.0 L 19.0,21.0 A 2.0,2.0 0.0 0,0 21.0,19.0 L 21.0,16.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Games" to
                    listOf(
                        PackPath("M 17.32,5.0 L 6.68,5.0 A 4.0,4.0 0.0 0,0 2.7019999999999995,8.59 L 2.6849999999999996,8.741999999999999 C 2.604,9.416 2.0,14.456 2.0,16.0 A 3.0,3.0 0.0 0,0 5.0,19.0 C 6.0,19.0 6.5,18.5 7.0,18.0 L 8.414,16.586 A 2.0,2.0 0.0 0,1 9.828,16.0 L 14.172,16.0 A 2.0,2.0 0.0 0,1 15.586,16.586 L 17.0,18.0 C 17.5,18.5 18.0,19.0 19.0,19.0 A 3.0,3.0 0.0 0,0 22.0,16.0 C 22.0,14.455 21.396,9.416 21.315,8.742 Q 21.305,8.667000000000002 21.298000000000002,8.591000000000001 A 4.0,4.0 0.0 0,0 17.32,5.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 6.0,11.0 L 10.0,11.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,9.0 L 8.0,13.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 15.0,12.0 L 15.01,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 18.0,10.0 L 18.01,10.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Gesture" to
                    listOf(
                        PackPath("M 18.0,11.0 L 18.0,6.0 A 2.0,2.0 0.0 0,0 16.0,4.0 A 2.0,2.0 0.0 0,0 14.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.0,10.0 L 14.0,4.0 A 2.0,2.0 0.0 0,0 12.0,2.0 A 2.0,2.0 0.0 0,0 10.0,4.0 L 10.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 10.0,10.5 L 10.0,6.0 A 2.0,2.0 0.0 0,0 8.0,4.0 A 2.0,2.0 0.0 0,0 6.0,6.0 L 6.0,14.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 18.0,8.0 A 2.0,2.0 0.0 1,1 22.0,8.0 L 22.0,14.0 A 8.0,8.0 0.0 0,1 14.0,22.0 L 12.0,22.0 C 9.2,22.0 7.5,21.14 6.01,19.66 L 2.4099999999999997,16.06 A 2.0,2.0 0.0 0,1 5.24,13.239999999999998 L 7.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "GridOn" to
                    listOf(
                        PackPath("M 3.0,9.0 L 21.0,9.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.0,15.0 L 21.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 9.0,3.0 L 9.0,21.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 15.0,3.0 L 15.0,21.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 5.0,3.0 L 19.0,3.0 A 2.0,2.0 0.0 0,1 21.0,5.0 L 21.0,19.0 A 2.0,2.0 0.0 0,1 19.0,21.0 L 5.0,21.0 A 2.0,2.0 0.0 0,1 3.0,19.0 L 3.0,5.0 A 2.0,2.0 0.0 0,1 5.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Groups" to
                    listOf(
                        PackPath("M 16.0,21.0 L 16.0,19.0 A 4.0,4.0 0.0 0,0 12.0,15.0 L 6.0,15.0 A 4.0,4.0 0.0 0,0 2.0,19.0 L 2.0,21.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 16.0,3.128 A 4.0,4.0 0.0 0,1 16.0,10.872", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 22.0,21.0 L 22.0,19.0 A 4.0,4.0 0.0 0,0 19.0,15.129999999999999", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 5.0,7.0 A 4.0,4.0 0.0 1,0 13.0,7.0 A 4.0,4.0 0.0 1,0 5.0,7.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Hd" to
                    listOf(
                        PackPath("M 10.0,12.0 L 6.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 10.0,15.0 L 10.0,9.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.0,14.5 A 0.5,0.5 0.0 0,0 14.5,15.0 L 15.5,15.0 A 2.5,2.5 0.0 0,0 18.0,12.5 L 18.0,11.5 A 2.5,2.5 0.0 0,0 15.5,9.0 L 14.5,9.0 A 0.5,0.5 0.0 0,0 14.0,9.5 L 14.0,14.5", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 6.0,15.0 L 6.0,9.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 4.0,5.0 L 20.0,5.0 A 2.0,2.0 0.0 0,1 22.0,7.0 L 22.0,17.0 A 2.0,2.0 0.0 0,1 20.0,19.0 L 4.0,19.0 A 2.0,2.0 0.0 0,1 2.0,17.0 L 2.0,7.0 A 2.0,2.0 0.0 0,1 4.0,5.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "History" to
                    listOf(
                        PackPath("M 12.0,6.0 L 12.0,12.0 L 16.0,14.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,12.0 A 10.0,10.0 0.0 1,0 22.0,12.0 A 10.0,10.0 0.0 1,0 2.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "HistoryEdu" to
                    listOf(
                        PackPath("M 12.0,5.0 L 12.0,21.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 20.001,19.0 A 2.0,2.0 0.0 0,0 22.0,17.0 L 22.0,5.0 A 2.0,2.0 0.0 0,0 20.001,3.0 L 16.0,3.002 A 5.0,5.0 0.0 0,0 12.0,5.0 A 5.0,5.0 0.0 0,0 8.0,3.0 L 4.0,3.0 A 2.0,2.0 0.0 0,0 2.0,5.0 L 2.0,17.0 A 2.0,2.0 0.0 0,0 3.999,19.0 L 8.0,19.0 A 5.0,5.0 0.0 0,1 12.0,21.0 A 5.0,5.0 0.0 0,1 16.0,19.0 L 20.001,19.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Home" to
                    listOf(
                        PackPath("M 15.0,21.0 L 15.0,13.0 A 1.0,1.0 0.0 0,0 14.0,12.0 L 10.0,12.0 A 1.0,1.0 0.0 0,0 9.0,13.0 L 9.0,21.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.0,10.0 A 2.0,2.0 0.0 0,1 3.709,8.472 L 10.709,2.4719999999999995 A 2.0,2.0 0.0 0,1 13.291,2.4719999999999995 L 20.291,8.472 A 2.0,2.0 0.0 0,1 21.0,10.0 L 21.0,19.0 A 2.0,2.0 0.0 0,1 19.0,21.0 L 5.0,21.0 A 2.0,2.0 0.0 0,1 3.0,19.0 L 3.0,10.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Info" to
                    listOf(
                        PackPath("M 12.0,16.0 L 12.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 12.0,8.0 L 12.01,8.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,12.0 A 10.0,10.0 0.0 1,0 22.0,12.0 A 10.0,10.0 0.0 1,0 2.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Keyboard" to
                    listOf(
                        PackPath("M 10.0,8.0 L 10.01,8.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 12.0,12.0 L 12.01,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.0,8.0 L 14.01,8.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 16.0,12.0 L 16.01,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 18.0,8.0 L 18.01,8.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 6.0,8.0 L 6.01,8.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 7.0,16.0 L 17.0,16.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,12.0 L 8.01,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 4.0,4.0 L 20.0,4.0 A 2.0,2.0 0.0 0,1 22.0,6.0 L 22.0,18.0 A 2.0,2.0 0.0 0,1 20.0,20.0 L 4.0,20.0 A 2.0,2.0 0.0 0,1 2.0,18.0 L 2.0,6.0 A 2.0,2.0 0.0 0,1 4.0,4.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "KeyboardArrowDown" to
                    listOf(
                        PackPath("M 6.0,9.0 L 12.0,15.0 L 18.0,9.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Launch" to
                    listOf(
                        PackPath("M 15.0,3.0 L 21.0,3.0 L 21.0,9.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 10.0,14.0 L 21.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 18.0,13.0 L 18.0,19.0 A 2.0,2.0 0.0 0,1 16.0,21.0 L 5.0,21.0 A 2.0,2.0 0.0 0,1 3.0,19.0 L 3.0,8.0 A 2.0,2.0 0.0 0,1 5.0,6.0 L 11.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Layers" to
                    listOf(
                        PackPath("M 12.83,2.18 A 2.0,2.0 0.0 0,0 11.17,2.18 L 2.6,6.08 A 1.0,1.0 0.0 0,0 2.6,7.91 L 11.18,11.82 A 2.0,2.0 0.0 0,0 12.84,11.82 L 21.42,7.92 A 1.0,1.0 0.0 0,0 21.42,6.09 L 12.83,2.18", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,12.0 A 1.0,1.0 0.0 0,0 2.58,12.91 L 11.18,16.82 A 2.0,2.0 0.0 0,0 12.83,16.82 L 21.41,12.92 A 1.0,1.0 0.0 0,0 22.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,17.0 A 1.0,1.0 0.0 0,0 2.58,17.91 L 11.18,21.82 A 2.0,2.0 0.0 0,0 12.83,21.82 L 21.41,17.92 A 1.0,1.0 0.0 0,0 22.0,17.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "LibraryBooks" to
                    listOf(
                        PackPath("M 7.0,3.0 L 7.0,21.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 20.4,18.9 C 20.599999999999998,19.4 20.299999999999997,20.0 19.799999999999997,20.2 L 17.9,20.9 C 17.4,21.099999999999998 16.799999999999997,20.799999999999997 16.599999999999998,20.299999999999997 L 11.1,5.1 C 10.9,4.6 11.2,3.9999999999999996 11.7,3.8 L 13.6,3.0999999999999996 C 14.1,2.8999999999999995 14.7,3.1999999999999997 14.9,3.6999999999999997 L 20.4,18.9", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 4.0,3.0 L 10.0,3.0 A 1.0,1.0 0.0 0,1 11.0,4.0 L 11.0,20.0 A 1.0,1.0 0.0 0,1 10.0,21.0 L 4.0,21.0 A 1.0,1.0 0.0 0,1 3.0,20.0 L 3.0,4.0 A 1.0,1.0 0.0 0,1 4.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Login" to
                    listOf(
                        PackPath("M 10.0,17.0 L 15.0,12.0 L 10.0,7.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 15.0,12.0 L 3.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 15.0,3.0 L 19.0,3.0 A 2.0,2.0 0.0 0,1 21.0,5.0 L 21.0,19.0 A 2.0,2.0 0.0 0,1 19.0,21.0 L 15.0,21.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "MenuBook" to
                    listOf(
                        PackPath("M 12.0,5.0 L 12.0,21.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 20.001,19.0 A 2.0,2.0 0.0 0,0 22.0,17.0 L 22.0,5.0 A 2.0,2.0 0.0 0,0 20.001,3.0 L 16.0,3.002 A 5.0,5.0 0.0 0,0 12.0,5.0 A 5.0,5.0 0.0 0,0 8.0,3.0 L 4.0,3.0 A 2.0,2.0 0.0 0,0 2.0,5.0 L 2.0,17.0 A 2.0,2.0 0.0 0,0 3.999,19.0 L 8.0,19.0 A 5.0,5.0 0.0 0,1 12.0,21.0 A 5.0,5.0 0.0 0,1 16.0,19.0 L 20.001,19.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "MoreVert" to
                    listOf(
                        PackPath("M 11.0,12.0 A 1.0,1.0 0.0 1,0 13.0,12.0 A 1.0,1.0 0.0 1,0 11.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 11.0,5.0 A 1.0,1.0 0.0 1,0 13.0,5.0 A 1.0,1.0 0.0 1,0 11.0,5.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 11.0,19.0 A 1.0,1.0 0.0 1,0 13.0,19.0 A 1.0,1.0 0.0 1,0 11.0,19.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Notifications" to
                    listOf(
                        PackPath("M 10.268,21.0 A 2.0,2.0 0.0 0,0 13.732000000000001,21.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.262,15.326 A 1.0,1.0 0.0 0,0 4.0,17.0 L 20.0,17.0 A 1.0,1.0 0.0 0,0 20.74,15.327 C 19.41,13.956 18.0,12.499 18.0,8.0 A 6.0,6.0 0.0 0,0 6.0,8.0 C 6.0,12.498999999999999 4.589,13.956 3.262,15.326", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "NotificationsOff" to
                    listOf(
                        PackPath("M 10.268,21.0 A 2.0,2.0 0.0 0,0 13.732000000000001,21.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 17.0,17.0 L 4.0,17.0 A 1.0,1.0 0.0 0,1 3.26,15.327 C 4.59,13.956 6.0,12.499 6.0,8.0 A 6.0,6.0 0.0 0,1 6.258,6.258", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,2.0 L 22.0,22.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.668,3.01 A 6.0,6.0 0.0 0,1 18.0,8.0 C 18.0,10.687 18.77,12.652999999999999 19.707,14.05", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Palette" to
                    listOf(
                        PackPath("M 12.0,22.0 A 10.0,10.0 0.0 0,1 12.0,2.0 A 10.0,9.0 0.0 0,1 22.0,11.0 A 5.0,5.0 0.0 0,1 17.0,16.0 L 14.75,16.0 A 1.75,1.75 0.0 0,0 13.35,18.8 L 13.65,19.2 A 1.75,1.75 0.0 0,1 12.25,22.0 L 12.0,22.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 13.0,6.5 A 0.5,0.5 0.0 1,0 14.0,6.5 A 0.5,0.5 0.0 1,0 13.0,6.5", fill = true, stroke = true, strokeWidth = 2f),
                        PackPath("M 17.0,10.5 A 0.5,0.5 0.0 1,0 18.0,10.5 A 0.5,0.5 0.0 1,0 17.0,10.5", fill = true, stroke = true, strokeWidth = 2f),
                        PackPath("M 6.0,12.5 A 0.5,0.5 0.0 1,0 7.0,12.5 A 0.5,0.5 0.0 1,0 6.0,12.5", fill = true, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,7.5 A 0.5,0.5 0.0 1,0 9.0,7.5 A 0.5,0.5 0.0 1,0 8.0,7.5", fill = true, stroke = true, strokeWidth = 2f),
                    ),
                "Pause" to
                    listOf(
                        PackPath("M 15.0,3.0 L 18.0,3.0 A 1.0,1.0 0.0 0,1 19.0,4.0 L 19.0,20.0 A 1.0,1.0 0.0 0,1 18.0,21.0 L 15.0,21.0 A 1.0,1.0 0.0 0,1 14.0,20.0 L 14.0,4.0 A 1.0,1.0 0.0 0,1 15.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 6.0,3.0 L 9.0,3.0 A 1.0,1.0 0.0 0,1 10.0,4.0 L 10.0,20.0 A 1.0,1.0 0.0 0,1 9.0,21.0 L 6.0,21.0 A 1.0,1.0 0.0 0,1 5.0,20.0 L 5.0,4.0 A 1.0,1.0 0.0 0,1 6.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "PlayArrow" to
                    listOf(
                        PackPath("M 5.0,5.0 A 2.0,2.0 0.0 0,1 8.008,3.2720000000000002 L 20.005,10.27 A 2.0,2.0 0.0 0,1 20.008,13.728 L 8.008,20.728 A 2.0,2.0 0.0 0,1 5.0,19.0 L 5.0,5.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "PlayCircle" to
                    listOf(
                        PackPath("M 9.0,9.003 A 1.0,1.0 0.0 0,1 10.517,8.144 L 15.514,11.141 A 1.0,1.0 0.0 0,1 15.514,12.859 L 10.517,15.856 A 1.0,1.0 0.0 0,1 9.0,14.996 L 9.0,9.003", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,12.0 A 10.0,10.0 0.0 1,0 22.0,12.0 A 10.0,10.0 0.0 1,0 2.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "PlaylistPlay" to
                    listOf(
                        PackPath("M 21.0,5.0 L 3.0,5.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 10.0,12.0 L 3.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 10.0,19.0 L 3.0,19.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 15.0,12.003 A 1.0,1.0 0.0 0,1 16.517,11.144 L 21.514,14.141 A 1.0,1.0 0.0 0,1 21.514,15.859 L 16.517,18.856 A 1.0,1.0 0.0 0,1 15.0,17.996000000000002 L 15.0,12.003", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Public" to
                    listOf(
                        PackPath("M 12.0,2.0 A 14.5,14.5 0.0 0,0 12.0,22.0 A 14.5,14.5 0.0 0,0 12.0,2.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,12.0 L 22.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,12.0 A 10.0,10.0 0.0 1,0 22.0,12.0 A 10.0,10.0 0.0 1,0 2.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "QueueMusic" to
                    listOf(
                        PackPath("M 16.0,5.0 L 3.0,5.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 11.0,12.0 L 3.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 11.0,19.0 L 3.0,19.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 21.0,16.0 L 21.0,5.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 15.0,16.0 A 3.0,3.0 0.0 1,0 21.0,16.0 A 3.0,3.0 0.0 1,0 15.0,16.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Remove" to
                    listOf(
                        PackPath("M 5.0,12.0 L 19.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Reorder" to
                    listOf(
                        PackPath("M 8.0,12.0 A 1.0,1.0 0.0 1,0 10.0,12.0 A 1.0,1.0 0.0 1,0 8.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,5.0 A 1.0,1.0 0.0 1,0 10.0,5.0 A 1.0,1.0 0.0 1,0 8.0,5.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,19.0 A 1.0,1.0 0.0 1,0 10.0,19.0 A 1.0,1.0 0.0 1,0 8.0,19.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.0,12.0 A 1.0,1.0 0.0 1,0 16.0,12.0 A 1.0,1.0 0.0 1,0 14.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.0,5.0 A 1.0,1.0 0.0 1,0 16.0,5.0 A 1.0,1.0 0.0 1,0 14.0,5.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.0,19.0 A 1.0,1.0 0.0 1,0 16.0,19.0 A 1.0,1.0 0.0 1,0 14.0,19.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Repeat" to
                    listOf(
                        PackPath("M 17.0,2.0 L 21.0,6.0 L 17.0,10.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.0,11.0 L 3.0,10.0 A 4.0,4.0 0.0 0,1 7.0,6.0 L 21.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 7.0,22.0 L 3.0,18.0 L 7.0,14.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 21.0,13.0 L 21.0,14.0 A 4.0,4.0 0.0 0,1 17.0,18.0 L 3.0,18.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "RepeatOne" to
                    listOf(
                        PackPath("M 17.0,2.0 L 21.0,6.0 L 17.0,10.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.0,11.0 L 3.0,10.0 A 4.0,4.0 0.0 0,1 7.0,6.0 L 21.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 7.0,22.0 L 3.0,18.0 L 7.0,14.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 21.0,13.0 L 21.0,14.0 A 4.0,4.0 0.0 0,1 17.0,18.0 L 3.0,18.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 11.0,10.0 L 12.0,10.0 L 12.0,14.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Replay10" to
                    listOf(
                        PackPath("M 3.0,12.0 A 9.0,9.0 0.0 1,0 12.0,3.0 A 9.75,9.75 0.0 0,0 5.26,5.74 L 3.0,8.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.0,3.0 L 3.0,8.0 L 8.0,8.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Restore" to
                    listOf(
                        PackPath("M 3.0,12.0 A 9.0,9.0 0.0 1,0 12.0,3.0 A 9.75,9.75 0.0 0,0 5.26,5.74 L 3.0,8.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.0,3.0 L 3.0,8.0 L 8.0,8.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "RoundedCorner" to
                    listOf(
                        PackPath("M 12.0,3.0 C 19.2,3.0 21.0,4.8 21.0,12.0 C 21.0,19.2 19.2,21.0 12.0,21.0 C 4.800000000000001,21.0 3.0,19.2 3.0,12.0 C 3.0,4.800000000000001 4.8,3.0 12.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "RssFeed" to
                    listOf(
                        PackPath("M 4.0,11.0 A 9.0,9.0 0.0 0,1 13.0,20.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 4.0,4.0 A 16.0,16.0 0.0 0,1 20.0,20.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 4.0,19.0 A 1.0,1.0 0.0 1,0 6.0,19.0 A 1.0,1.0 0.0 1,0 4.0,19.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "SaveAlt" to
                    listOf(
                        PackPath("M 12.0,15.0 L 12.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 21.0,15.0 L 21.0,19.0 A 2.0,2.0 0.0 0,1 19.0,21.0 L 5.0,21.0 A 2.0,2.0 0.0 0,1 3.0,19.0 L 3.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 7.0,10.0 L 12.0,15.0 L 17.0,10.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Schedule" to
                    listOf(
                        PackPath("M 12.0,6.0 L 12.0,12.0 L 16.0,14.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,12.0 A 10.0,10.0 0.0 1,0 22.0,12.0 A 10.0,10.0 0.0 1,0 2.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Search" to
                    listOf(
                        PackPath("M 21.0,21.0 L 16.66,16.66", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.0,11.0 A 8.0,8.0 0.0 1,0 19.0,11.0 A 8.0,8.0 0.0 1,0 3.0,11.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Settings" to
                    listOf(
                        PackPath("M 9.671,4.136 A 2.34,2.34 0.0 0,1 14.329999999999998,4.136 A 2.34,2.34 0.0 0,0 17.648999999999997,6.051 A 2.34,2.34 0.0 0,1 19.979,10.084 A 2.34,2.34 0.0 0,0 19.979,13.915 A 2.34,2.34 0.0 0,1 17.649,17.948 A 2.34,2.34 0.0 0,0 14.330000000000002,19.863 A 2.34,2.34 0.0 0,1 9.671000000000003,19.863 A 2.34,2.34 0.0 0,0 6.351000000000003,17.948 A 2.34,2.34 0.0 0,1 4.021000000000003,13.915 A 2.34,2.34 0.0 0,0 4.021000000000003,10.084 A 2.34,2.34 0.0 0,1 6.35,6.051 A 2.34,2.34 0.0 0,0 9.669,4.136", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 9.0,12.0 A 3.0,3.0 0.0 1,0 15.0,12.0 A 3.0,3.0 0.0 1,0 9.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Share" to
                    listOf(
                        PackPath("M 8.59,13.51 L 15.42,17.49", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 15.41,6.51 L 8.59,10.49", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 15.0,5.0 A 3.0,3.0 0.0 1,0 21.0,5.0 A 3.0,3.0 0.0 1,0 15.0,5.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.0,12.0 A 3.0,3.0 0.0 1,0 9.0,12.0 A 3.0,3.0 0.0 1,0 3.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 15.0,19.0 A 3.0,3.0 0.0 1,0 21.0,19.0 A 3.0,3.0 0.0 1,0 15.0,19.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "ShortText" to
                    listOf(
                        PackPath("M 22.0,2.0 L 2.0,2.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 6.0,6.0 L 8.0,6.0 A 2.0,2.0 0.0 0,1 10.0,8.0 L 10.0,20.0 A 2.0,2.0 0.0 0,1 8.0,22.0 L 6.0,22.0 A 2.0,2.0 0.0 0,1 4.0,20.0 L 4.0,8.0 A 2.0,2.0 0.0 0,1 6.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 16.0,6.0 L 18.0,6.0 A 2.0,2.0 0.0 0,1 20.0,8.0 L 20.0,13.0 A 2.0,2.0 0.0 0,1 18.0,15.0 L 16.0,15.0 A 2.0,2.0 0.0 0,1 14.0,13.0 L 14.0,8.0 A 2.0,2.0 0.0 0,1 16.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "SkipNext" to
                    listOf(
                        PackPath("M 21.0,4.0 L 21.0,20.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 6.029,4.285 A 2.0,2.0 0.0 0,0 3.0,6.0 L 3.0,18.0 A 2.0,2.0 0.0 0,0 6.029,19.715 L 16.026,13.716999999999999 A 2.0,2.0 0.0 0,0 16.029,10.284999999999998 L 6.029,4.285", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "SkipPrevious" to
                    listOf(
                        PackPath("M 17.971,4.285 A 2.0,2.0 0.0 0,1 21.0,6.0 L 21.0,18.0 A 2.0,2.0 0.0 0,1 17.971,19.715 L 7.974,13.716999999999999 A 2.0,2.0 0.0 0,1 7.971,10.284999999999998 L 17.971,4.285", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.0,20.0 L 3.0,4.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "SmartDisplay" to
                    listOf(
                        PackPath("M 15.033,9.44 A 0.647,0.647 0.0 0,1 15.033,10.559999999999999 L 10.968,12.911999999999999 A 0.645,0.645 0.0 0,1 10.0,12.351999999999999 L 10.0,7.648 A 0.645,0.645 0.0 0,1 10.967,7.087999999999999 L 15.033,9.44", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 12.0,17.0 L 12.0,21.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,21.0 L 16.0,21.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 4.0,3.0 L 20.0,3.0 A 2.0,2.0 0.0 0,1 22.0,5.0 L 22.0,15.0 A 2.0,2.0 0.0 0,1 20.0,17.0 L 4.0,17.0 A 2.0,2.0 0.0 0,1 2.0,15.0 L 2.0,5.0 A 2.0,2.0 0.0 0,1 4.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "SmartToy" to
                    listOf(
                        PackPath("M 12.0,8.0 L 12.0,4.0 L 8.0,4.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,14.0 L 4.0,14.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 20.0,14.0 L 22.0,14.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 15.0,13.0 L 15.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 9.0,13.0 L 9.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 6.0,8.0 L 18.0,8.0 A 2.0,2.0 0.0 0,1 20.0,10.0 L 20.0,18.0 A 2.0,2.0 0.0 0,1 18.0,20.0 L 6.0,20.0 A 2.0,2.0 0.0 0,1 4.0,18.0 L 4.0,10.0 A 2.0,2.0 0.0 0,1 6.0,8.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Speed" to
                    listOf(
                        PackPath("M 12.0,14.0 L 16.0,10.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.34,19.0 A 10.0,10.0 0.0 1,1 20.66,19.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "SportsEsports" to
                    listOf(
                        PackPath("M 17.32,5.0 L 6.68,5.0 A 4.0,4.0 0.0 0,0 2.7019999999999995,8.59 L 2.6849999999999996,8.741999999999999 C 2.604,9.416 2.0,14.456 2.0,16.0 A 3.0,3.0 0.0 0,0 5.0,19.0 C 6.0,19.0 6.5,18.5 7.0,18.0 L 8.414,16.586 A 2.0,2.0 0.0 0,1 9.828,16.0 L 14.172,16.0 A 2.0,2.0 0.0 0,1 15.586,16.586 L 17.0,18.0 C 17.5,18.5 18.0,19.0 19.0,19.0 A 3.0,3.0 0.0 0,0 22.0,16.0 C 22.0,14.455 21.396,9.416 21.315,8.742 Q 21.305,8.667000000000002 21.298000000000002,8.591000000000001 A 4.0,4.0 0.0 0,0 17.32,5.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 6.0,11.0 L 10.0,11.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,9.0 L 8.0,13.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 15.0,12.0 L 15.01,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 18.0,10.0 L 18.01,10.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Star" to
                    listOf(
                        PackPath("M 11.525,2.295 A 0.53,0.53 0.0 0,1 12.475,2.295 L 14.785,6.974 A 2.12,2.12 0.0 0,0 16.38,8.134 L 21.546,8.89 A 0.53,0.53 0.0 0,1 21.84,9.794 L 18.104,13.432 A 2.12,2.12 0.0 0,0 17.493,15.31 L 18.375,20.45 A 0.53,0.53 0.0 0,1 17.604,21.009999999999998 L 12.985999999999999,18.581999999999997 A 2.12,2.12 0.0 0,0 11.012999999999998,18.581999999999997 L 6.396,21.01 A 0.53,0.53 0.0 0,1 5.6259999999999994,20.450000000000003 L 6.507,15.311000000000003 A 2.12,2.12 0.0 0,0 5.896,13.432000000000004 L 2.16,9.795 A 0.53,0.53 0.0 0,1 2.454,8.889 L 7.619,8.133999999999999 A 2.12,2.12 0.0 0,0 9.216,6.973999999999998 L 11.525,2.295", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "StarBorder" to
                    listOf(
                        PackPath("M 11.525,2.295 A 0.53,0.53 0.0 0,1 12.475,2.295 L 14.785,6.974 A 2.12,2.12 0.0 0,0 16.38,8.134 L 21.546,8.89 A 0.53,0.53 0.0 0,1 21.84,9.794 L 18.104,13.432 A 2.12,2.12 0.0 0,0 17.493,15.31 L 18.375,20.45 A 0.53,0.53 0.0 0,1 17.604,21.009999999999998 L 12.985999999999999,18.581999999999997 A 2.12,2.12 0.0 0,0 11.012999999999998,18.581999999999997 L 6.396,21.01 A 0.53,0.53 0.0 0,1 5.6259999999999994,20.450000000000003 L 6.507,15.311000000000003 A 2.12,2.12 0.0 0,0 5.896,13.432000000000004 L 2.16,9.795 A 0.53,0.53 0.0 0,1 2.454,8.889 L 7.619,8.133999999999999 A 2.12,2.12 0.0 0,0 9.216,6.973999999999998 L 11.525,2.295", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "StayCurrentPortrait" to
                    listOf(
                        PackPath("M 12.0,18.0 L 12.01,18.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,2.0 L 16.0,2.0 A 2.0,2.0 0.0 0,1 18.0,4.0 L 18.0,20.0 A 2.0,2.0 0.0 0,1 16.0,22.0 L 8.0,22.0 A 2.0,2.0 0.0 0,1 6.0,20.0 L 6.0,4.0 A 2.0,2.0 0.0 0,1 8.0,2.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Stop" to
                    listOf(
                        PackPath("M 5.0,3.0 L 19.0,3.0 A 2.0,2.0 0.0 0,1 21.0,5.0 L 21.0,19.0 A 2.0,2.0 0.0 0,1 19.0,21.0 L 5.0,21.0 A 2.0,2.0 0.0 0,1 3.0,19.0 L 3.0,5.0 A 2.0,2.0 0.0 0,1 5.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Subscriptions" to
                    listOf(
                        PackPath("M 21.0,5.0 L 3.0,5.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 10.0,12.0 L 3.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 10.0,19.0 L 3.0,19.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 15.0,12.003 A 1.0,1.0 0.0 0,1 16.517,11.144 L 21.514,14.141 A 1.0,1.0 0.0 0,1 21.514,15.859 L 16.517,18.856 A 1.0,1.0 0.0 0,1 15.0,17.996000000000002 L 15.0,12.003", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Subtitles" to
                    listOf(
                        PackPath("M 7.0,15.0 L 11.0,15.0 M 15.0,15.0 L 17.0,15.0 M 7.0,11.0 L 9.0,11.0 M 13.0,11.0 L 17.0,11.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 5.0,5.0 L 19.0,5.0 A 2.0,2.0 0.0 0,1 21.0,7.0 L 21.0,17.0 A 2.0,2.0 0.0 0,1 19.0,19.0 L 5.0,19.0 A 2.0,2.0 0.0 0,1 3.0,17.0 L 3.0,7.0 A 2.0,2.0 0.0 0,1 5.0,5.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "SwapVert" to
                    listOf(
                        PackPath("M 21.0,16.0 L 17.0,20.0 L 13.0,16.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 17.0,20.0 L 17.0,4.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 3.0,8.0 L 7.0,4.0 L 11.0,8.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 7.0,4.0 L 7.0,20.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Swipe" to
                    listOf(
                        PackPath("M 18.0,11.0 L 18.0,6.0 A 2.0,2.0 0.0 0,0 16.0,4.0 A 2.0,2.0 0.0 0,0 14.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.0,10.0 L 14.0,4.0 A 2.0,2.0 0.0 0,0 12.0,2.0 A 2.0,2.0 0.0 0,0 10.0,4.0 L 10.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 10.0,10.5 L 10.0,6.0 A 2.0,2.0 0.0 0,0 8.0,4.0 A 2.0,2.0 0.0 0,0 6.0,6.0 L 6.0,14.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 18.0,8.0 A 2.0,2.0 0.0 1,1 22.0,8.0 L 22.0,14.0 A 8.0,8.0 0.0 0,1 14.0,22.0 L 12.0,22.0 C 9.2,22.0 7.5,21.14 6.01,19.66 L 2.4099999999999997,16.06 A 2.0,2.0 0.0 0,1 5.24,13.239999999999998 L 7.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "SwipeVertical" to
                    listOf(
                        PackPath("M 12.0,2.0 L 12.0,22.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,18.0 L 12.0,22.0 L 16.0,18.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,6.0 L 12.0,2.0 L 16.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "SystemUpdateAlt" to
                    listOf(
                        PackPath("M 3.0,12.0 A 9.0,9.0 0.0 0,1 12.0,3.0 A 9.75,9.75 0.0 0,1 18.740000000000002,5.74 L 21.0,8.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 21.0,3.0 L 21.0,8.0 L 16.0,8.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 21.0,12.0 A 9.0,9.0 0.0 0,1 12.0,21.0 A 9.75,9.75 0.0 0,1 5.26,18.259999999999998 L 3.0,16.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,16.0 L 3.0,16.0 L 3.0,21.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Tab" to
                    listOf(
                        PackPath("M 3.0,9.0 L 21.0,9.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 5.0,3.0 L 19.0,3.0 A 2.0,2.0 0.0 0,1 21.0,5.0 L 21.0,19.0 A 2.0,2.0 0.0 0,1 19.0,21.0 L 5.0,21.0 A 2.0,2.0 0.0 0,1 3.0,19.0 L 3.0,5.0 A 2.0,2.0 0.0 0,1 5.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "TextFields" to
                    listOf(
                        PackPath("M 12.0,4.0 L 12.0,20.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 4.0,7.0 L 4.0,5.0 A 1.0,1.0 0.0 0,1 5.0,4.0 L 19.0,4.0 A 1.0,1.0 0.0 0,1 20.0,5.0 L 20.0,7.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 9.0,20.0 L 15.0,20.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "ThumbDown" to
                    listOf(
                        PackPath("M 9.0,18.12 L 10.0,14.0 L 4.17,14.0 A 2.0,2.0 0.0 0,1 2.25,11.44 L 4.58,3.4399999999999995 A 2.0,2.0 0.0 0,1 6.5,2.0 L 20.0,2.0 A 2.0,2.0 0.0 0,1 22.0,4.0 L 22.0,12.0 A 2.0,2.0 0.0 0,1 20.0,14.0 L 17.240000000000002,14.0 A 2.0,2.0 0.0 0,0 15.450000000000003,15.11 L 12.0,22.0 A 3.13,3.13 0.0 0,1 9.0,18.12", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 17.0,14.0 L 17.0,2.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "ThumbUp" to
                    listOf(
                        PackPath("M 15.0,5.88 L 14.0,10.0 L 19.83,10.0 A 2.0,2.0 0.0 0,1 21.75,12.56 L 19.42,20.560000000000002 A 2.0,2.0 0.0 0,1 17.5,22.0 L 4.0,22.0 A 2.0,2.0 0.0 0,1 2.0,20.0 L 2.0,12.0 A 2.0,2.0 0.0 0,1 4.0,10.0 L 6.76,10.0 A 2.0,2.0 0.0 0,0 8.55,8.89 L 12.0,2.0 A 3.13,3.13 0.0 0,1 15.0,5.88", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 7.0,10.0 L 7.0,22.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Timer" to
                    listOf(
                        PackPath("M 10.0,2.0 L 14.0,2.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 12.0,14.0 L 15.0,11.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 4.0,14.0 A 8.0,8.0 0.0 1,0 20.0,14.0 A 8.0,8.0 0.0 1,0 4.0,14.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Upload" to
                    listOf(
                        PackPath("M 12.0,3.0 L 12.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 17.0,8.0 L 12.0,3.0 L 7.0,8.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 21.0,15.0 L 21.0,19.0 A 2.0,2.0 0.0 0,1 19.0,21.0 L 5.0,21.0 A 2.0,2.0 0.0 0,1 3.0,19.0 L 3.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "VerticalAlignBottom" to
                    listOf(
                        PackPath("M 22.0,22.0 L 22.0,2.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 4.0,4.0 L 16.0,4.0 A 2.0,2.0 0.0 0,1 18.0,6.0 L 18.0,8.0 A 2.0,2.0 0.0 0,1 16.0,10.0 L 4.0,10.0 A 2.0,2.0 0.0 0,1 2.0,8.0 L 2.0,6.0 A 2.0,2.0 0.0 0,1 4.0,4.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 11.0,14.0 L 16.0,14.0 A 2.0,2.0 0.0 0,1 18.0,16.0 L 18.0,18.0 A 2.0,2.0 0.0 0,1 16.0,20.0 L 11.0,20.0 A 2.0,2.0 0.0 0,1 9.0,18.0 L 9.0,16.0 A 2.0,2.0 0.0 0,1 11.0,14.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "VideoCall" to
                    listOf(
                        PackPath("M 16.0,13.0 L 21.223,16.482 A 0.5,0.5 0.0 0,0 22.0,16.066 L 22.0,7.87 A 0.5,0.5 0.0 0,0 21.248,7.438 L 16.0,10.5", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 4.0,6.0 L 14.0,6.0 A 2.0,2.0 0.0 0,1 16.0,8.0 L 16.0,16.0 A 2.0,2.0 0.0 0,1 14.0,18.0 L 4.0,18.0 A 2.0,2.0 0.0 0,1 2.0,16.0 L 2.0,8.0 A 2.0,2.0 0.0 0,1 4.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "VideoLibrary" to
                    listOf(
                        PackPath("M 16.0,6.0 L 20.0,20.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 12.0,6.0 L 12.0,20.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 8.0,8.0 L 8.0,20.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 4.0,4.0 L 4.0,20.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "Visibility" to
                    listOf(
                        PackPath("M 2.062,12.348 A 1.0,1.0 0.0 0,1 2.062,11.652000000000001 A 10.75,10.75 0.0 0,1 21.938000000000002,11.652000000000001 A 1.0,1.0 0.0 0,1 21.938000000000002,12.348 A 10.75,10.75 0.0 0,1 2.062000000000001,12.348", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 9.0,12.0 A 3.0,3.0 0.0 1,0 15.0,12.0 A 3.0,3.0 0.0 1,0 9.0,12.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "VisibilityOff" to
                    listOf(
                        PackPath("M 10.733,5.076 A 10.744,10.744 0.0 0,1 21.938000000000002,11.651 A 1.0,1.0 0.0 0,1 21.938000000000002,12.347 A 10.8,10.8 0.0 0,1 20.494000000000003,14.837", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.084,14.158 A 3.0,3.0 0.0 0,1 9.841999999999999,9.916", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 17.479,17.499 A 10.75,10.75 0.0 0,1 2.0619999999999994,12.347999999999999 A 1.0,1.0 0.0 0,1 2.0619999999999994,11.652 A 10.75,10.75 0.0 0,1 6.507999999999999,6.5089999999999995", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 2.0,2.0 L 22.0,22.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "VolumeDown" to
                    listOf(
                        PackPath("M 11.0,4.702 A 0.705,0.705 0.0 0,0 9.797,4.204 L 6.413,7.587 A 1.4,1.4 0.0 0,1 5.416,8.0 L 3.0,8.0 A 1.0,1.0 0.0 0,0 2.0,9.0 L 2.0,15.0 A 1.0,1.0 0.0 0,0 3.0,16.0 L 5.416,16.0 A 1.4,1.4 0.0 0,1 6.413,16.413 L 9.796,19.797 A 0.705,0.705 0.0 0,0 11.0,19.298 L 11.0,4.702", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 16.0,9.0 A 5.0,5.0 0.0 0,1 16.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "VolumeUp" to
                    listOf(
                        PackPath("M 11.0,4.702 A 0.705,0.705 0.0 0,0 9.797,4.204 L 6.413,7.587 A 1.4,1.4 0.0 0,1 5.416,8.0 L 3.0,8.0 A 1.0,1.0 0.0 0,0 2.0,9.0 L 2.0,15.0 A 1.0,1.0 0.0 0,0 3.0,16.0 L 5.416,16.0 A 1.4,1.4 0.0 0,1 6.413,16.413 L 9.796,19.797 A 0.705,0.705 0.0 0,0 11.0,19.298 L 11.0,4.702", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 16.0,9.0 A 5.0,5.0 0.0 0,1 16.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 19.364,18.364 A 9.0,9.0 0.0 0,0 19.364,5.636000000000001", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "WebStories" to
                    listOf(
                        PackPath("M 15.0,18.0 L 10.0,18.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 18.0,14.0 L 10.0,14.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 4.0,22.0 L 20.0,22.0 A 2.0,2.0 0.0 0,0 22.0,20.0 L 22.0,4.0 A 2.0,2.0 0.0 0,0 20.0,2.0 L 8.0,2.0 A 2.0,2.0 0.0 0,0 6.0,4.0 L 6.0,20.0 A 2.0,2.0 0.0 0,1 2.0,20.0 L 2.0,11.0 A 2.0,2.0 0.0 0,1 4.0,9.0 L 6.0,9.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 11.0,6.0 L 17.0,6.0 A 1.0,1.0 0.0 0,1 18.0,7.0 L 18.0,9.0 A 1.0,1.0 0.0 0,1 17.0,10.0 L 11.0,10.0 A 1.0,1.0 0.0 0,1 10.0,9.0 L 10.0,7.0 A 1.0,1.0 0.0 0,1 11.0,6.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "download" to
                    listOf(
                        PackPath("M 12.0,15.0 L 12.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 21.0,15.0 L 21.0,19.0 A 2.0,2.0 0.0 0,1 19.0,21.0 L 5.0,21.0 A 2.0,2.0 0.0 0,1 3.0,19.0 L 3.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 7.0,10.0 L 12.0,15.0 L 17.0,10.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "dual_screen" to
                    listOf(
                        PackPath("M 3.0,9.0 L 21.0,9.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 9.0,21.0 L 9.0,9.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 5.0,3.0 L 19.0,3.0 A 2.0,2.0 0.0 0,1 21.0,5.0 L 21.0,19.0 A 2.0,2.0 0.0 0,1 19.0,21.0 L 5.0,21.0 A 2.0,2.0 0.0 0,1 3.0,19.0 L 3.0,5.0 A 2.0,2.0 0.0 0,1 5.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "splitscreen_bottom" to
                    listOf(
                        PackPath("M 3.0,15.0 L 21.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 5.0,3.0 L 19.0,3.0 A 2.0,2.0 0.0 0,1 21.0,5.0 L 21.0,19.0 A 2.0,2.0 0.0 0,1 19.0,21.0 L 5.0,21.0 A 2.0,2.0 0.0 0,1 3.0,19.0 L 3.0,5.0 A 2.0,2.0 0.0 0,1 5.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "touch_double" to
                    listOf(
                        PackPath("M 22.0,14.0 A 8.0,8.0 0.0 0,1 14.0,22.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 18.0,11.0 L 18.0,10.0 A 2.0,2.0 0.0 0,0 16.0,8.0 A 2.0,2.0 0.0 0,0 14.0,10.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.0,10.0 L 14.0,9.0 A 2.0,2.0 0.0 0,0 12.0,7.0 A 2.0,2.0 0.0 0,0 10.0,9.0 L 10.0,10.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 10.0,9.5 L 10.0,4.0 A 2.0,2.0 0.0 0,0 8.0,2.0 A 2.0,2.0 0.0 0,0 6.0,4.0 L 6.0,14.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 18.0,11.0 A 2.0,2.0 0.0 1,1 22.0,11.0 L 22.0,14.0 A 8.0,8.0 0.0 0,1 14.0,22.0 L 12.0,22.0 C 9.2,22.0 7.5,21.14 6.01,19.66 L 2.4099999999999997,16.06 A 2.0,2.0 0.0 0,1 5.24,13.239999999999998 L 7.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "touch_long" to
                    listOf(
                        PackPath("M 22.0,14.0 A 8.0,8.0 0.0 0,1 14.0,22.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 18.0,11.0 L 18.0,10.0 A 2.0,2.0 0.0 0,0 16.0,8.0 A 2.0,2.0 0.0 0,0 14.0,10.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 14.0,10.0 L 14.0,9.0 A 2.0,2.0 0.0 0,0 12.0,7.0 A 2.0,2.0 0.0 0,0 10.0,9.0 L 10.0,10.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 10.0,9.5 L 10.0,4.0 A 2.0,2.0 0.0 0,0 8.0,2.0 A 2.0,2.0 0.0 0,0 6.0,4.0 L 6.0,14.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 18.0,11.0 A 2.0,2.0 0.0 1,1 22.0,11.0 L 22.0,14.0 A 8.0,8.0 0.0 0,1 14.0,22.0 L 12.0,22.0 C 9.2,22.0 7.5,21.14 6.01,19.66 L 2.4099999999999997,16.06 A 2.0,2.0 0.0 0,1 5.24,13.239999999999998 L 7.0,15.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
                "video_template" to
                    listOf(
                        PackPath("M 4.0,3.0 L 20.0,3.0 A 1.0,1.0 0.0 0,1 21.0,4.0 L 21.0,9.0 A 1.0,1.0 0.0 0,1 20.0,10.0 L 4.0,10.0 A 1.0,1.0 0.0 0,1 3.0,9.0 L 3.0,4.0 A 1.0,1.0 0.0 0,1 4.0,3.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 4.0,14.0 L 11.0,14.0 A 1.0,1.0 0.0 0,1 12.0,15.0 L 12.0,20.0 A 1.0,1.0 0.0 0,1 11.0,21.0 L 4.0,21.0 A 1.0,1.0 0.0 0,1 3.0,20.0 L 3.0,15.0 A 1.0,1.0 0.0 0,1 4.0,14.0", fill = false, stroke = true, strokeWidth = 2f),
                        PackPath("M 17.0,14.0 L 20.0,14.0 A 1.0,1.0 0.0 0,1 21.0,15.0 L 21.0,20.0 A 1.0,1.0 0.0 0,1 20.0,21.0 L 17.0,21.0 A 1.0,1.0 0.0 0,1 16.0,20.0 L 16.0,15.0 A 1.0,1.0 0.0 0,1 17.0,14.0", fill = false, stroke = true, strokeWidth = 2f),
                    ),
            ),
    )

internal val IconoirPackData: PackData =
    PackData(
        viewport = 24f,
        defaultStroke = 1.5f,
        icons =
            mapOf(
                "Add" to
                    listOf(
                        PackPath("M 6.0,12.0 L 12.0,12.0 M 18.0,12.0 L 12.0,12.0 L 12.0,6.0 M 12.0,12.0 L 12.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "ArrowBack" to
                    listOf(
                        PackPath("M 21.0,12.0 L 3.0,12.0 L 11.5,3.5 M 3.0,12.0 L 11.5,20.5", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "ArrowDropDown" to
                    listOf(
                        PackPath("M 6.0,9.0 L 12.0,15.0 L 18.0,9.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "AutoDelete" to
                    listOf(
                        PackPath("M 20.0,9.0 L 18.005,20.3463 C 17.8369,21.3026 17.0062,22.0 16.0353,22.0 L 7.96474,22.0 C 6.99379,22.0 6.1631,21.3026 5.99496,20.3463 L 4.0,9.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 21.0,6.0 L 15.375,6.0 M 3.0,6.0 L 8.625,6.0 L 8.625,4.0 C 8.625,2.89543 9.52043,2.0 10.625,2.0 L 13.375,2.0 C 14.4796,2.0 15.375,2.89543 15.375,4.0 L 15.375,6.0 M 8.625,6.0 L 15.375,6.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Backup" to
                    listOf(
                        PackPath("M 12.0,22.0 L 12.0,13.0 L 15.5,16.5 M 12.0,13.0 L 8.5,16.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 20.0,17.6073 C 21.4937,17.0221 23.0,15.6889 23.0,13.0 C 23.0,9.0 19.6667,8.0 18.0,8.0 C 18.0,6.0 18.0,2.0 12.0,2.0 C 6.0,2.0 6.0,6.0 6.0,8.0 C 4.33333,8.0 1.0,9.0 1.0,13.0 C 1.0,15.6889 2.50628,17.0221 4.0,17.6073", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "BorderStyle" to
                    listOf(
                        PackPath("M 4.0,20.01 L 4.01,19.9989", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 4.0,16.01 L 4.01,15.9989", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 4.0,8.01 L 4.01,7.99889", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 4.0,4.01 L 4.01,3.99889", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 8.0,4.01 L 8.01,3.99889", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 16.0,4.01 L 16.01,3.99889", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 20.0,4.01 L 20.01,3.99889", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 20.0,8.01 L 20.01,7.99889", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 8.0,20.01 L 8.01,19.9989", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 16.0,20.01 L 16.01,19.9989", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 20.0,20.01 L 20.01,19.9989", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 20.0,16.01 L 20.01,15.9989", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 4.0,12.0 L 12.0,12.0 M 20.0,12.0 L 12.0,12.0 L 12.0,4.0 M 12.0,12.0 L 12.0,20.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Brightness7" to
                    listOf(
                        PackPath("M 12.0,7.0 L 13.5307,8.30448 L 15.5355,8.46447 L 15.6955,10.4693 L 17.0,12.0 L 15.6955,13.5307 L 15.5355,15.5355 L 13.5307,15.6955 L 12.0,17.0 L 10.4693,15.6955 L 8.46447,15.5355 L 8.30448,13.5307 L 7.0,12.0 L 8.30448,10.4693 L 8.46447,8.46447 L 10.4693,8.30448 L 12.0,7.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 10.4693,15.6955 L 12.0,17.0 L 12.0,7.0 L 10.4693,8.30448 L 8.46447,8.46447 L 8.30448,10.4693 L 7.0,12.0 L 8.30448,13.5307 L 8.46447,15.5355 L 10.4693,15.6955", fill = true, stroke = false, strokeWidth = 0f),
                        PackPath("M 21.0,3.6 L 21.0,20.4 C 21.0,20.7314 20.7314,21.0 20.4,21.0 L 3.6,21.0 C 3.26863,21.0 3.0,20.7314 3.0,20.4 L 3.0,3.6 C 3.0,3.26863 3.26863,3.0 3.6,3.0 L 20.4,3.0 C 20.7314,3.0 21.0,3.26863 21.0,3.6", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "BrightnessAuto" to
                    listOf(
                        PackPath("M 12.0,7.0 L 13.5307,8.30448 L 15.5355,8.46447 L 15.6955,10.4693 L 17.0,12.0 L 15.6955,13.5307 L 15.5355,15.5355 L 13.5307,15.6955 L 12.0,17.0 L 10.4693,15.6955 L 8.46447,15.5355 L 8.30448,13.5307 L 7.0,12.0 L 8.30448,10.4693 L 8.46447,8.46447 L 10.4693,8.30448 L 12.0,7.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 10.4693,15.6955 L 12.0,17.0 L 12.0,7.0 L 10.4693,8.30448 L 8.46447,8.46447 L 8.30448,10.4693 L 7.0,12.0 L 8.30448,13.5307 L 8.46447,15.5355 L 10.4693,15.6955", fill = true, stroke = false, strokeWidth = 0f),
                        PackPath("M 21.0,3.6 L 21.0,20.4 C 21.0,20.7314 20.7314,21.0 20.4,21.0 L 3.6,21.0 C 3.26863,21.0 3.0,20.7314 3.0,20.4 L 3.0,3.6 C 3.0,3.26863 3.26863,3.0 3.6,3.0 L 20.4,3.0 C 20.7314,3.0 21.0,3.26863 21.0,3.6", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "BrightnessHigh" to
                    listOf(
                        PackPath("M 12.0,7.0 L 13.5307,8.30448 L 15.5355,8.46447 L 15.6955,10.4693 L 17.0,12.0 L 15.6955,13.5307 L 15.5355,15.5355 L 13.5307,15.6955 L 12.0,17.0 L 10.4693,15.6955 L 8.46447,15.5355 L 8.30448,13.5307 L 7.0,12.0 L 8.30448,10.4693 L 8.46447,8.46447 L 10.4693,8.30448 L 12.0,7.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 10.4693,15.6955 L 12.0,17.0 L 12.0,7.0 L 10.4693,8.30448 L 8.46447,8.46447 L 8.30448,10.4693 L 7.0,12.0 L 8.30448,13.5307 L 8.46447,15.5355 L 10.4693,15.6955", fill = true, stroke = false, strokeWidth = 0f),
                        PackPath("M 21.0,3.6 L 21.0,20.4 C 21.0,20.7314 20.7314,21.0 20.4,21.0 L 3.6,21.0 C 3.26863,21.0 3.0,20.7314 3.0,20.4 L 3.0,3.6 C 3.0,3.26863 3.26863,3.0 3.6,3.0 L 20.4,3.0 C 20.7314,3.0 21.0,3.26863 21.0,3.6", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Chat" to
                    listOf(
                        PackPath("M 17.0,12.5 C 17.2761,12.5 17.5,12.2761 17.5,12.0 C 17.5,11.7239 17.2761,11.5 17.0,11.5 C 16.7239,11.5 16.5,11.7239 16.5,12.0 C 16.5,12.2761 16.7239,12.5 17.0,12.5", fill = true, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,12.5 C 12.2761,12.5 12.5,12.2761 12.5,12.0 C 12.5,11.7239 12.2761,11.5 12.0,11.5 C 11.7239,11.5 11.5,11.7239 11.5,12.0 C 11.5,12.2761 11.7239,12.5 12.0,12.5", fill = true, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 7.0,12.5 C 7.27614,12.5 7.5,12.2761 7.5,12.0 C 7.5,11.7239 7.27614,11.5 7.0,11.5 C 6.72386,11.5 6.5,11.7239 6.5,12.0 C 6.5,12.2761 6.72386,12.5 7.0,12.5", fill = true, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,22.0 C 17.5228,22.0 22.0,17.5228 22.0,12.0 C 22.0,6.47715 17.5228,2.0 12.0,2.0 C 6.47715,2.0 2.0,6.47715 2.0,12.0 C 2.0,13.8214 2.48697,15.5291 3.33782,17.0 L 2.5,21.5 L 7.0,20.6622 C 8.47087,21.513 10.1786,22.0 12.0,22.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Check" to
                    listOf(
                        PackPath("M 5.0,13.0 L 9.0,17.0 L 19.0,7.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "CheckCircle" to
                    listOf(
                        PackPath("M 7.0,12.5 L 10.0,15.5 L 17.0,8.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,22.0 C 17.5228,22.0 22.0,17.5228 22.0,12.0 C 22.0,6.47715 17.5228,2.0 12.0,2.0 C 6.47715,2.0 2.0,6.47715 2.0,12.0 C 2.0,17.5228 6.47715,22.0 12.0,22.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "ChevronLeft" to
                    listOf(
                        PackPath("M 15.0,6.0 L 9.0,12.0 L 15.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "ChevronRight" to
                    listOf(
                        PackPath("M 9.0,6.0 L 15.0,12.0 L 9.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Close" to
                    listOf(
                        PackPath("M 16.8198,20.7684 L 3.75317,3.96836 C 3.44664,3.57425 3.72749,3.0 4.22678,3.0 L 6.70655,3.0 C 6.8917,3.0 7.06649,3.08548 7.18016,3.23164 L 20.2468,20.0316 C 20.5534,20.4258 20.2725,21.0 19.7732,21.0 L 17.2935,21.0 C 17.1083,21.0 16.9335,20.9145 16.8198,20.7684", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 20.0,3.0 L 4.0,21.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "ClosedCaption" to
                    listOf(
                        PackPath("M 1.0,15.0 L 1.0,9.0 C 1.0,5.68629 3.68629,3.0 7.0,3.0 L 17.0,3.0 C 20.3137,3.0 23.0,5.68629 23.0,9.0 L 23.0,15.0 C 23.0,18.3137 20.3137,21.0 17.0,21.0 L 7.0,21.0 C 3.68629,21.0 1.0,18.3137 1.0,15.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 10.5,10.0 L 10.3284,9.82843 C 9.79799,9.29799 9.07857,9.0 8.32843,9.0 L 8.32843,9.0 C 6.76633,9.0 5.5,10.2663 5.5,11.8284 L 5.5,12.1716 C 5.5,13.7337 6.76633,15.0 8.32843,15.0 L 8.32843,15.0 C 9.07857,15.0 9.79799,14.702 10.3284,14.1716 L 10.5,14.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 18.5,10.0 L 18.3284,9.82843 C 17.798,9.29799 17.0786,9.0 16.3284,9.0 L 16.3284,9.0 C 14.7663,9.0 13.5,10.2663 13.5,11.8284 L 13.5,12.1716 C 13.5,13.7337 14.7663,15.0 16.3284,15.0 L 16.3284,15.0 C 17.0786,15.0 17.798,14.702 18.3284,14.1716 L 18.5,14.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Code" to
                    listOf(
                        PackPath("M 13.5,6.0 L 10.0,18.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 6.5,8.5 L 3.0,12.0 L 6.5,15.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 17.5,8.5 L 21.0,12.0 L 17.5,15.5", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Contrast" to
                    listOf(
                        PackPath("M 3.0,11.5066 C 3.0,16.7497 7.25034,21.0 12.4934,21.0 C 16.2209,21.0 19.4466,18.8518 21.0,15.7259 C 12.4934,15.7259 8.27411,11.5066 8.27411,3.0 C 5.14821,4.55344 3.0,7.77915 3.0,11.5066", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Copyright" to
                    listOf(
                        PackPath("M 12.0,22.0 C 17.5228,22.0 22.0,17.5228 22.0,12.0 C 22.0,6.47715 17.5228,2.0 12.0,2.0 C 6.47715,2.0 2.0,6.47715 2.0,12.0 C 2.0,17.5228 6.47715,22.0 12.0,22.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 13.5,9.17071 C 13.1872,9.06015 12.8506,9.0 12.5,9.0 C 10.8431,9.0 9.5,10.3431 9.5,12.0 C 9.5,13.6569 10.8431,15.0 12.5,15.0 C 12.8506,15.0 13.1872,14.9398 13.5,14.8293", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Dashboard" to
                    listOf(
                        PackPath("M 15.0,15.8 C 15.0,14.0327 12.0,11.0 12.0,11.0 C 12.0,11.0 9.0,14.0327 9.0,15.8 C 9.0,17.5673 10.3431,19.0 12.0,19.0 C 13.6569,19.0 15.0,17.5673 15.0,15.8", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,4.0 L 12.0,8.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 3.5,7.5 L 6.5,10.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 17.5,10.5 L 20.5,7.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 2.0,17.0 L 6.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 18.0,17.0 L 22.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Delete" to
                    listOf(
                        PackPath("M 20.0,9.0 L 18.005,20.3463 C 17.8369,21.3026 17.0062,22.0 16.0353,22.0 L 7.96474,22.0 C 6.99379,22.0 6.1631,21.3026 5.99496,20.3463 L 4.0,9.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 21.0,6.0 L 15.375,6.0 M 3.0,6.0 L 8.625,6.0 L 8.625,4.0 C 8.625,2.89543 9.52043,2.0 10.625,2.0 L 13.375,2.0 C 14.4796,2.0 15.375,2.89543 15.375,4.0 L 15.375,6.0 M 8.625,6.0 L 15.375,6.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "DeleteSweep" to
                    listOf(
                        PackPath("M 20.0,9.0 L 18.005,20.3463 C 17.8369,21.3026 17.0062,22.0 16.0353,22.0 L 7.96474,22.0 C 6.99379,22.0 6.1631,21.3026 5.99496,20.3463 L 4.0,9.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 21.0,6.0 L 15.375,6.0 M 3.0,6.0 L 8.625,6.0 L 8.625,4.0 C 8.625,2.89543 9.52043,2.0 10.625,2.0 L 13.375,2.0 C 14.4796,2.0 15.375,2.89543 15.375,4.0 L 15.375,6.0 M 8.625,6.0 L 15.375,6.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "DoneAll" to
                    listOf(
                        PackPath("M 1.5,12.5 L 5.57574,16.5757 C 5.81005,16.8101 6.18995,16.8101 6.42426,16.5757 L 9.0,14.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 16.0,7.0 L 12.0,11.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 7.0,12.0 L 11.5757,16.5757 C 11.8101,16.8101 12.1899,16.8101 12.4243,16.5757 L 22.0,7.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Download" to
                    listOf(
                        PackPath("M 6.0,20.0 L 18.0,20.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,4.0 L 12.0,16.0 L 15.5,12.5 M 12.0,16.0 L 8.5,12.5", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "DragIndicator" to
                    listOf(
                        PackPath("M 12.0,12.0 L 4.0,4.0 L 4.0,8.0 M 4.0,4.0 L 8.0,4.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,12.0 L 20.0,4.0 L 20.0,8.0 M 20.0,4.0 L 16.0,4.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,12.0 L 4.0,20.0 L 4.0,16.0 M 4.0,20.0 L 8.0,20.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,12.0 L 20.0,20.0 L 20.0,16.0 M 20.0,20.0 L 16.0,20.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "ExpandLess" to
                    listOf(
                        PackPath("M 6.0,15.0 L 12.0,9.0 L 18.0,15.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "ExpandMore" to
                    listOf(
                        PackPath("M 6.0,9.0 L 12.0,15.0 L 18.0,9.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Extension" to
                    listOf(
                        PackPath("M 4.0,14.0 L 4.0,18.4 C 4.0,18.7314 4.26863,19.0 4.6,19.0 L 10.0,19.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 19.0,14.0 L 19.0,18.4 C 19.0,18.7314 18.7314,19.0 18.4,19.0 L 14.0,19.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 14.0,5.0 L 18.4,5.0 C 18.7314,5.0 19.0,5.26863 19.0,5.6 L 19.0,10.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 4.0,10.0 L 4.0,5.6 C 4.0,5.26863 4.26863,5.0 4.6,5.0 L 10.0,5.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 14.0,19.0 L 14.0,20.0 C 14.0,21.1046 13.1046,22.0 12.0,22.0 C 10.8954,22.0 10.0,21.1046 10.0,20.0 L 10.0,19.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 4.0,10.0 L 5.0,10.0 C 6.10457,10.0 7.0,10.8954 7.0,12.0 C 7.0,13.1046 6.10457,14.0 5.0,14.0 L 4.0,14.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 19.0,10.0 L 20.0,10.0 C 21.1046,10.0 22.0,10.8954 22.0,12.0 C 22.0,13.1046 21.1046,14.0 20.0,14.0 L 19.0,14.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 14.0,5.0 L 14.0,4.0 C 14.0,2.89543 13.1046,2.0 12.0,2.0 C 10.8954,2.0 10.0,2.89543 10.0,4.0 L 10.0,5.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "FastForward" to
                    listOf(
                        PackPath("M 13.0,6.0 L 19.0,12.0 L 13.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 5.0,6.0 L 11.0,12.0 L 5.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "FastRewind" to
                    listOf(
                        PackPath("M 21.0441,5.70436 C 21.4402,5.41246 22.0,5.69531 22.0,6.1874 L 22.0,17.8126 C 22.0,18.3047 21.4402,18.5875 21.0441,18.2956 L 13.1555,12.483 C 12.8301,12.2432 12.8301,11.7568 13.1555,11.517 L 21.0441,5.70436", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 10.0441,5.70436 C 10.4402,5.41246 11.0,5.69531 11.0,6.1874 L 11.0,17.8126 C 11.0,18.3047 10.4402,18.5875 10.0441,18.2956 L 2.15555,12.483 C 1.8301,12.2432 1.8301,11.7568 2.15555,11.517 L 10.0441,5.70436", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "FormatSize" to
                    listOf(
                        PackPath("M 7.0,16.2485 C 7.0,16.0894 6.93679,15.9368 6.82426,15.8243 L 3.17574,12.1757 C 3.06321,12.0632 3.0,11.9106 3.0,11.7515 L 3.0,4.0 C 3.0,2.89543 3.89543,2.0 5.0,2.0 L 12.0,2.0 L 19.0,2.0 C 20.1046,2.0 21.0,2.89543 21.0,4.0 L 21.0,11.7515 C 21.0,11.9106 20.9368,12.0632 20.8243,12.1757 L 17.1757,15.8243 C 17.0632,15.9368 17.0,16.0894 17.0,16.2485 L 17.0,20.0 C 17.0,21.1046 16.1046,22.0 15.0,22.0 L 9.0,22.0 C 7.89543,22.0 7.0,21.1046 7.0,20.0 L 7.0,16.2485", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 9.5,11.5 L 10.0,10.4 M 14.5,11.5 L 14.0,10.4 L 12.0,6.0 L 10.0,10.4 M 14.0,10.4 L 10.0,10.4", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Forward10" to
                    listOf(
                        PackPath("M 13.0,6.0 L 19.0,12.0 L 13.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 5.0,6.0 L 11.0,12.0 L 5.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Forward30" to
                    listOf(
                        PackPath("M 13.0,6.0 L 19.0,12.0 L 13.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 5.0,6.0 L 11.0,12.0 L 5.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Fullscreen" to
                    listOf(
                        PackPath("M 7.0,4.0 L 4.0,4.0 L 4.0,7.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 17.0,4.0 L 20.0,4.0 L 20.0,7.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 7.0,20.0 L 4.0,20.0 L 4.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 17.0,20.0 L 20.0,20.0 L 20.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Games" to
                    listOf(
                        PackPath("M 17.5,17.5 C 20.0,21.0 23.9486,18.4151 23.0,15.0 C 21.5753,9.87113 20.8001,7.01556 20.3969,5.50793 C 20.1597,4.62136 19.3562,4.0 18.4384,4.0 L 5.56155,4.0 C 4.64382,4.0 3.844,4.62481 3.62085,5.515 C 2.7815,8.86349 2.0326,11.8016 1.14415,15.0 C 0.195501,18.4151 4.14415,21.0 6.64415,17.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 18.0,8.5 L 18.0111,8.51", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 16.49,7.0 L 16.5011,7.01", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 16.49,10.0 L 16.5011,10.01", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 15.0,8.5 L 15.0111,8.51", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 7.0,7.0 L 7.0,10.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 5.5,8.5 L 8.5,8.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 8.0,16.0 C 9.10457,16.0 10.0,15.1046 10.0,14.0 C 10.0,12.8954 9.10457,12.0 8.0,12.0 C 6.89543,12.0 6.0,12.8954 6.0,14.0 C 6.0,15.1046 6.89543,16.0 8.0,16.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 16.0,16.0 C 17.1046,16.0 18.0,15.1046 18.0,14.0 C 18.0,12.8954 17.1046,12.0 16.0,12.0 C 14.8954,12.0 14.0,12.8954 14.0,14.0 C 14.0,15.1046 14.8954,16.0 16.0,16.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Gesture" to
                    listOf(
                        PackPath("M 7.0,10.5 L 4.99591,13.1721 C 4.41845,13.9421 4.47127,15.0141 5.1216,15.7236 L 8.9055,19.8515 C 9.28432,20.2647 9.81826,20.5 10.3789,20.5 C 11.4651,20.5 13.2415,20.5 15.0,20.5 C 17.4,20.5 19.0,19.0 19.0,16.5 C 19.0,16.5 19.0,16.5 19.0,16.5 C 19.0,16.5 19.0,9.64287 19.0,7.92859", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 16.0,8.49995 C 16.0,8.49995 16.0,8.37483 16.0,7.92852 C 16.0,5.6428 19.0,5.6428 19.0,7.92852", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 13.0,8.50008 C 13.0,8.50008 13.0,7.91978 13.0,7.02715 M 13.0,6.50008 C 13.0,6.50008 13.0,6.804 13.0,7.02715 M 16.0,8.50008 C 16.0,8.50008 16.0,8.37496 16.0,7.92865 C 16.0,7.70549 16.0,7.25031 16.0,7.02715 C 16.0,4.74144 13.0,4.74144 13.0,7.02715", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 13.0,8.50008 C 13.0,8.50008 13.0,7.91978 13.0,7.02715 C 13.0,4.74144 16.0,4.74144 16.0,7.02715 C 16.0,7.25031 16.0,7.70549 16.0,7.92865 C 16.0,8.37496 16.0,8.50008 16.0,8.50008", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 10.0,8.50005 C 10.0,8.50005 10.0,7.85719 10.0,6.50005 C 10.0,4.21434 13.0,4.21434 13.0,6.50005 C 13.0,6.50005 13.0,6.50005 13.0,6.50005 C 13.0,6.50005 13.0,6.80397 13.0,7.02713 C 13.0,7.91975 13.0,8.50005 13.0,8.50005", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 7.0,13.5001 L 7.0,6.50006 C 7.0,5.67164 7.67157,5.00006 8.5,5.00006 L 8.5,5.00006 C 9.32843,5.00006 10.0,5.55527 10.0,6.38369 C 10.0,6.42151 10.0,6.4603 10.0,6.50006 C 10.0,7.85721 10.0,8.50006 10.0,8.50006", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "GridOn" to
                    listOf(
                        PackPath("M 14.0,20.4 L 14.0,14.6 C 14.0,14.2686 14.2686,14.0 14.6,14.0 L 20.4,14.0 C 20.7314,14.0 21.0,14.2686 21.0,14.6 L 21.0,20.4 C 21.0,20.7314 20.7314,21.0 20.4,21.0 L 14.6,21.0 C 14.2686,21.0 14.0,20.7314 14.0,20.4", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 3.0,20.4 L 3.0,14.6 C 3.0,14.2686 3.26863,14.0 3.6,14.0 L 9.4,14.0 C 9.73137,14.0 10.0,14.2686 10.0,14.6 L 10.0,20.4 C 10.0,20.7314 9.73137,21.0 9.4,21.0 L 3.6,21.0 C 3.26863,21.0 3.0,20.7314 3.0,20.4", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 14.0,9.4 L 14.0,3.6 C 14.0,3.26863 14.2686,3.0 14.6,3.0 L 20.4,3.0 C 20.7314,3.0 21.0,3.26863 21.0,3.6 L 21.0,9.4 C 21.0,9.73137 20.7314,10.0 20.4,10.0 L 14.6,10.0 C 14.2686,10.0 14.0,9.73137 14.0,9.4", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 3.0,9.4 L 3.0,3.6 C 3.0,3.26863 3.26863,3.0 3.6,3.0 L 9.4,3.0 C 9.73137,3.0 10.0,3.26863 10.0,3.6 L 10.0,9.4 C 10.0,9.73137 9.73137,10.0 9.4,10.0 L 3.6,10.0 C 3.26863,10.0 3.0,9.73137 3.0,9.4", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Groups" to
                    listOf(
                        PackPath("M 1.0,20.0 L 1.0,19.0 C 1.0,15.134 4.13401,12.0 8.0,12.0 L 8.0,12.0 C 11.866,12.0 15.0,15.134 15.0,19.0 L 15.0,20.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 13.0,14.0 L 13.0,14.0 C 13.0,11.2386 15.2386,9.0 18.0,9.0 L 18.0,9.0 C 20.7614,9.0 23.0,11.2386 23.0,14.0 L 23.0,14.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 8.0,12.0 C 10.2091,12.0 12.0,10.2091 12.0,8.0 C 12.0,5.79086 10.2091,4.0 8.0,4.0 C 5.79086,4.0 4.0,5.79086 4.0,8.0 C 4.0,10.2091 5.79086,12.0 8.0,12.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 18.0,9.0 C 19.6569,9.0 21.0,7.65685 21.0,6.0 C 21.0,4.34315 19.6569,3.0 18.0,3.0 C 16.3431,3.0 15.0,4.34315 15.0,6.0 C 15.0,7.65685 16.3431,9.0 18.0,9.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Hd" to
                    listOf(
                        PackPath("M 3.0,7.0 L 3.0,12.0 M 3.0,17.0 L 3.0,12.0 L 10.0,12.0 L 10.0,7.0 M 10.0,12.0 L 10.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 13.0,12.0 L 13.0,7.0 C 17.0,7.0 21.0,7.0 21.0,12.0 C 21.0,17.0 17.0,17.0 13.0,17.0 L 13.0,12.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "History" to
                    listOf(
                        PackPath("M 12.0,6.0 L 12.0,12.0 L 18.0,12.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 21.8883,10.5 C 21.1645,5.68874 17.013,2.0 12.0,2.0 C 6.47715,2.0 2.0,6.47715 2.0,12.0 C 2.0,17.5228 6.47715,22.0 12.0,22.0 C 16.1006,22.0 19.6248,19.5318 21.1679,16.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 17.0,16.0 L 21.4,16.0 C 21.7314,16.0 22.0,16.2686 22.0,16.6 L 22.0,21.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "HistoryEdu" to
                    listOf(
                        PackPath("M 4.0,19.0 L 4.0,5.0 C 4.0,3.89543 4.89543,3.0 6.0,3.0 L 19.4,3.0 C 19.7314,3.0 20.0,3.26863 20.0,3.6 L 20.0,16.7143", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 6.0,17.0 L 20.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 6.0,21.0 L 20.0,21.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 6.0,21.0 C 4.89543,21.0 4.0,20.1046 4.0,19.0 C 4.0,17.8954 4.89543,17.0 6.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 9.0,7.0 L 15.0,7.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Home" to
                    listOf(
                        PackPath("M 2.0,8.0 L 11.7317,3.13416 C 11.9006,3.04971 12.0994,3.0497 12.2683,3.13416 L 22.0,8.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 20.0,11.0 L 20.0,19.0 C 20.0,20.1046 19.1046,21.0 18.0,21.0 L 6.0,21.0 C 4.89543,21.0 4.0,20.1046 4.0,19.0 L 4.0,11.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Info" to
                    listOf(
                        PackPath("M 12.0,11.5 L 12.0,16.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,7.51 L 12.01,7.49889", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,22.0 C 17.5228,22.0 22.0,17.5228 22.0,12.0 C 22.0,6.47715 17.5228,2.0 12.0,2.0 C 6.47715,2.0 2.0,6.47715 2.0,12.0 C 2.0,17.5228 6.47715,22.0 12.0,22.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Keyboard" to
                    listOf(
                        PackPath("M 19.0,7.0 L 19.0,5.0 L 5.0,5.0 L 5.0,7.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,5.0 L 12.0,19.0 L 10.0,19.0 M 12.0,19.0 L 14.0,19.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "KeyboardArrowDown" to
                    listOf(
                        PackPath("M 6.0,9.0 L 12.0,15.0 L 18.0,9.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Launch" to
                    listOf(
                        PackPath("M 8.0,21.0 L 20.4,21.0 C 20.7314,21.0 21.0,20.7314 21.0,20.4 L 21.0,3.6 C 21.0,3.26863 20.7314,3.0 20.4,3.0 L 3.6,3.0 C 3.26863,3.0 3.0,3.26863 3.0,3.6 L 3.0,16.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 10.0,6.0 L 18.0,6.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 6.0,6.0 L 7.0,6.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 3.5,20.5 L 12.0,12.0 L 12.0,16.0 M 12.0,12.0 L 8.0,12.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Layers" to
                    listOf(
                        PackPath("M 7.0,18.0 L 10.5,18.0 L 14.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 7.0,14.0 L 7.5,14.0 L 8.0,14.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 7.0,10.0 L 8.5,10.0 L 10.0,10.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 7.0,2.0 L 16.5,2.0 L 21.0,6.5 L 21.0,19.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 3.0,20.5 L 3.0,6.5 C 3.0,5.67157 3.67157,5.0 4.5,5.0 L 14.2515,5.0 C 14.4106,5.0 14.5632,5.06321 14.6757,5.17574 L 17.8243,8.32426 C 17.9368,8.43679 18.0,8.5894 18.0,8.74853 L 18.0,20.5 C 18.0,21.3284 17.3284,22.0 16.5,22.0 L 4.5,22.0 C 3.67157,22.0 3.0,21.3284 3.0,20.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 14.0,5.0 L 14.0,8.4 C 14.0,8.73137 14.2686,9.0 14.6,9.0 L 18.0,9.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "LibraryBooks" to
                    listOf(
                        PackPath("M 5.0,19.5 L 5.0,5.0 C 5.0,3.89543 5.89543,3.0 7.0,3.0 L 18.4,3.0 C 18.7314,3.0 19.0,3.26863 19.0,3.6 L 19.0,21.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 9.0,7.0 L 15.0,7.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 6.5,15.0 L 19.0,15.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 6.5,18.0 L 19.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 6.5,21.0 L 19.0,21.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 6.5,18.0 C 5.5,18.0 5.0,17.3284 5.0,16.5 C 5.0,15.6716 5.5,15.0 6.5,15.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 6.5,21.0 C 5.5,21.0 5.0,20.3284 5.0,19.5 C 5.0,18.6716 5.5,18.0 6.5,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Login" to
                    listOf(
                        PackPath("M 19.0,12.0 L 12.0,12.0 L 15.0,15.0 M 12.0,12.0 L 15.0,9.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 19.0,6.0 L 19.0,5.0 C 19.0,3.89543 18.1046,3.0 17.0,3.0 L 7.0,3.0 C 5.89543,3.0 5.0,3.89543 5.0,5.0 L 5.0,19.0 C 5.0,20.1046 5.89543,21.0 7.0,21.0 L 17.0,21.0 C 18.1046,21.0 19.0,20.1046 19.0,19.0 L 19.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "MenuBook" to
                    listOf(
                        PackPath("M 4.0,19.0 L 4.0,5.0 C 4.0,3.89543 4.89543,3.0 6.0,3.0 L 19.4,3.0 C 19.7314,3.0 20.0,3.26863 20.0,3.6 L 20.0,16.7143", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 6.0,17.0 L 20.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 6.0,21.0 L 20.0,21.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 6.0,21.0 C 4.89543,21.0 4.0,20.1046 4.0,19.0 C 4.0,17.8954 4.89543,17.0 6.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 9.0,7.0 L 15.0,7.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "MoreVert" to
                    listOf(
                        PackPath("M 12.0,12.5 C 12.2761,12.5 12.5,12.2761 12.5,12.0 C 12.5,11.7239 12.2761,11.5 12.0,11.5 C 11.7239,11.5 11.5,11.7239 11.5,12.0 C 11.5,12.2761 11.7239,12.5 12.0,12.5", fill = true, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,20.5 C 12.2761,20.5 12.5,20.2761 12.5,20.0 C 12.5,19.7239 12.2761,19.5 12.0,19.5 C 11.7239,19.5 11.5,19.7239 11.5,20.0 C 11.5,20.2761 11.7239,20.5 12.0,20.5", fill = true, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,4.5 C 12.2761,4.5 12.5,4.27614 12.5,4.0 C 12.5,3.72386 12.2761,3.5 12.0,3.5 C 11.7239,3.5 11.5,3.72386 11.5,4.0 C 11.5,4.27614 11.7239,4.5 12.0,4.5", fill = true, stroke = true, strokeWidth = 1.5f),
                    ),
                "Notifications" to
                    listOf(
                        PackPath("M 18.0,8.4 C 18.0,6.70261 17.3679,5.07475 16.2426,3.87452 C 15.1174,2.67428 13.5913,2.0 12.0,2.0 C 10.4087,2.0 8.88258,2.67428 7.75736,3.87452 C 6.63214,5.07475 6.0,6.70261 6.0,8.4 C 6.0,15.8667 3.0,18.0 3.0,18.0 L 21.0,18.0 C 21.0,18.0 18.0,15.8667 18.0,8.4", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 13.73,21.0 C 13.5542,21.3031 13.3019,21.5547 12.9982,21.7295 C 12.6946,21.9044 12.3504,21.9965 12.0,21.9965 C 11.6496,21.9965 11.3054,21.9044 11.0018,21.7295 C 10.6982,21.5547 10.4458,21.3031 10.27,21.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "NotificationsOff" to
                    listOf(
                        PackPath("M 6.27049,6.5 C 6.09277,7.10971 6.0,7.74975 6.0,8.4 C 6.0,15.8667 3.0,18.0 3.0,18.0 L 18.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 7.75732,3.87452 C 8.88254,2.67428 10.4087,2.0 12.0,2.0 C 13.5913,2.0 15.1174,2.67428 16.2426,3.87452 C 17.3678,5.07475 18.0,6.70261 18.0,8.4 C 18.0,15.8667 21.0,18.0 21.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 13.73,21.0 C 13.5542,21.3031 13.3019,21.5547 12.9982,21.7295 C 12.6946,21.9044 12.3504,21.9965 12.0,21.9965 C 11.6496,21.9965 11.3054,21.9044 11.0018,21.7295 C 10.6982,21.5547 10.4458,21.3031 10.27,21.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 3.0,3.0 L 21.0,21.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Palette" to
                    listOf(
                        PackPath("M 20.5096,9.54 C 20.4243,9.77932 20.2918,9.99909 20.12,10.1863 C 19.9483,10.3735 19.7407,10.5244 19.5096,10.63 C 18.2796,11.1806 17.2346,12.0745 16.5002,13.2045 C 15.7659,14.3345 15.3733,15.6524 15.3696,17.0 C 15.3711,17.4701 15.418,17.9389 15.5096,18.4 C 15.5707,18.6818 15.5747,18.973 15.5215,19.2564 C 15.4682,19.5397 15.3588,19.8096 15.1996,20.05 C 15.0649,20.2604 14.8877,20.4403 14.6793,20.5781 C 14.4709,20.7158 14.2359,20.8085 13.9896,20.85 C 13.4554,20.9504 12.9131,21.0006 12.3696,21.0 C 11.1638,21.0006 9.97011,20.7588 8.85952,20.2891 C 7.74893,19.8194 6.74405,19.1314 5.90455,18.2657 C 5.06506,17.4001 4.40807,16.3747 3.97261,15.2502 C 3.53714,14.1257 3.33208,12.9252 3.36959,11.72 C 3.4472,9.47279 4.3586,7.33495 5.92622,5.72296 C 7.49385,4.11097 9.60542,3.14028 11.8496,3.0 L 12.3596,3.0 C 14.0353,3.00042 15.6777,3.46869 17.1017,4.35207 C 18.5257,5.23544 19.6748,6.49885 20.4196,8.0 C 20.6488,8.47498 20.6812,9.02129 20.5096,9.52 L 20.5096,9.54", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 8.0,16.01 L 8.01,15.9989", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 6.0,12.01 L 6.01,11.9989", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 8.0,8.01 L 8.01,7.99889", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,6.01 L 12.01,5.99889", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 16.0,8.01 L 16.01,7.99889", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Pause" to
                    listOf(
                        PackPath("M 6.0,18.4 L 6.0,5.6 C 6.0,5.26863 6.26863,5.0 6.6,5.0 L 9.4,5.0 C 9.73137,5.0 10.0,5.26863 10.0,5.6 L 10.0,18.4 C 10.0,18.7314 9.73137,19.0 9.4,19.0 L 6.6,19.0 C 6.26863,19.0 6.0,18.7314 6.0,18.4", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 14.0,18.4 L 14.0,5.6 C 14.0,5.26863 14.2686,5.0 14.6,5.0 L 17.4,5.0 C 17.7314,5.0 18.0,5.26863 18.0,5.6 L 18.0,18.4 C 18.0,18.7314 17.7314,19.0 17.4,19.0 L 14.6,19.0 C 14.2686,19.0 14.0,18.7314 14.0,18.4", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "PlayArrow" to
                    listOf(
                        PackPath("M 6.90588,4.53682 C 6.50592,4.2998 6.0,4.58808 6.0,5.05299 L 6.0,18.947 C 6.0,19.4119 6.50592,19.7002 6.90588,19.4632 L 18.629,12.5162 C 19.0211,12.2838 19.0211,11.7162 18.629,11.4838 L 6.90588,4.53682", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "PlayCircle" to
                    listOf(
                        PackPath("M 6.90588,4.53682 C 6.50592,4.2998 6.0,4.58808 6.0,5.05299 L 6.0,18.947 C 6.0,19.4119 6.50592,19.7002 6.90588,19.4632 L 18.629,12.5162 C 19.0211,12.2838 19.0211,11.7162 18.629,11.4838 L 6.90588,4.53682", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "PlaylistPlay" to
                    listOf(
                        PackPath("M 22.0,17.5 L 18.5,20.0 L 18.5,15.0 L 22.0,17.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 2.0,5.0 L 20.0,5.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 2.0,11.0 L 20.0,11.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 2.0,17.0 L 14.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Public" to
                    listOf(
                        PackPath("M 12.0,22.0 C 17.5228,22.0 22.0,17.5228 22.0,12.0 C 22.0,6.47715 17.5228,2.0 12.0,2.0 C 6.47715,2.0 2.0,6.47715 2.0,12.0 C 2.0,17.5228 6.47715,22.0 12.0,22.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 2.5,12.5 L 8.0,14.5 L 7.0,18.0 L 8.0,21.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 17.0,20.5 L 16.5,18.0 L 14.0,17.0 L 14.0,13.5 L 17.0,12.5 L 21.5,13.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 19.0,5.5 L 18.5,7.0 L 15.0,7.5 L 15.0,10.5 L 17.5,9.5 L 19.5,9.5 L 21.5,10.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 2.5,10.5 L 5.0,8.5 L 7.5,8.0 L 9.5,5.0 L 8.5,3.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "QueueMusic" to
                    listOf(
                        PackPath("M 2.0,11.0 L 16.0,11.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 2.0,17.0 L 13.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 2.0,5.0 L 20.0,5.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 20.0,18.5 C 20.0,19.3284 19.3284,20.0 18.5,20.0 C 17.6716,20.0 17.0,19.3284 17.0,18.5 C 17.0,17.6716 17.6716,17.0 18.5,17.0 C 19.3284,17.0 20.0,17.6716 20.0,18.5 L 20.0,10.6 C 20.0,10.2686 20.2686,10.0 20.6,10.0 L 22.0,10.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Remove" to
                    listOf(
                        PackPath("M 6.0,12.0 L 18.0,12.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Reorder" to
                    listOf(
                        PackPath("M 12.0,12.0 L 4.0,4.0 L 4.0,8.0 M 4.0,4.0 L 8.0,4.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,12.0 L 20.0,4.0 L 20.0,8.0 M 20.0,4.0 L 16.0,4.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,12.0 L 4.0,20.0 L 4.0,16.0 M 4.0,20.0 L 8.0,20.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,12.0 L 20.0,20.0 L 20.0,16.0 M 20.0,20.0 L 16.0,20.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Repeat" to
                    listOf(
                        PackPath("M 17.0,17.0 L 8.0,17.0 C 6.33333,17.0 3.0,16.0 3.0,12.0 C 3.0,8.0 6.33333,7.0 8.0,7.0 L 16.0,7.0 C 17.6667,7.0 21.0,8.0 21.0,12.0 C 21.0,13.4943 20.5348,14.57 19.865,15.3312", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 14.5,14.5 L 17.0,17.0 L 14.5,19.5", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "RepeatOne" to
                    listOf(
                        PackPath("M 17.0,17.0 L 8.0,17.0 C 6.33333,17.0 3.0,16.0 3.0,12.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 8.0,7.0 L 16.0,7.0 C 17.6667,7.0 21.0,8.0 21.0,12.0 C 21.0,13.4943 20.5348,14.57 19.865,15.3312", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 14.5,14.5 L 17.0,17.0 L 14.5,19.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 4.0,8.0 L 4.0,5.0 L 4.0,3.0 L 2.0,4.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Replay10" to
                    listOf(
                        PackPath("M 12.0,6.0 L 12.0,12.0 L 18.0,12.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 21.8883,10.5 C 21.1645,5.68874 17.013,2.0 12.0,2.0 C 6.47715,2.0 2.0,6.47715 2.0,12.0 C 2.0,17.5228 6.47715,22.0 12.0,22.0 C 16.1006,22.0 19.6248,19.5318 21.1679,16.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 17.0,16.0 L 21.4,16.0 C 21.7314,16.0 22.0,16.2686 22.0,16.6 L 22.0,21.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Restore" to
                    listOf(
                        PackPath("M 12.0,6.0 L 12.0,12.0 L 18.0,12.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 21.8883,10.5 C 21.1645,5.68874 17.013,2.0 12.0,2.0 C 6.47715,2.0 2.0,6.47715 2.0,12.0 C 2.0,17.5228 6.47715,22.0 12.0,22.0 C 16.1006,22.0 19.6248,19.5318 21.1679,16.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 17.0,16.0 L 21.4,16.0 C 21.7314,16.0 22.0,16.2686 22.0,16.6 L 22.0,21.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "RoundedCorner" to
                    listOf(
                        PackPath("M 4.0,20.01 L 4.01,19.9989", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 4.0,16.01 L 4.01,15.9989", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 4.0,8.01 L 4.01,7.99889", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 4.0,4.01 L 4.01,3.99889", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 8.0,4.01 L 8.01,3.99889", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 16.0,4.01 L 16.01,3.99889", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 20.0,4.01 L 20.01,3.99889", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 20.0,8.01 L 20.01,7.99889", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 8.0,20.01 L 8.01,19.9989", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 16.0,20.01 L 16.01,19.9989", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 20.0,20.01 L 20.01,19.9989", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 20.0,16.01 L 20.01,15.9989", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 4.0,12.0 L 12.0,12.0 M 20.0,12.0 L 12.0,12.0 L 12.0,4.0 M 12.0,12.0 L 12.0,20.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "RssFeed" to
                    listOf(
                        PackPath("M 12.0,19.0 C 12.0,14.8 9.2,12.0 5.0,12.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 19.0,19.0 C 19.0,10.6 13.4,5.0 5.0,5.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 5.0,19.01 L 5.01,18.9989", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "SaveAlt" to
                    listOf(
                        PackPath("M 6.0,20.0 L 18.0,20.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,4.0 L 12.0,16.0 L 15.5,12.5 M 12.0,16.0 L 8.5,12.5", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Schedule" to
                    listOf(
                        PackPath("M 12.0,6.0 L 12.0,12.0 L 18.0,12.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,22.0 C 17.5228,22.0 22.0,17.5228 22.0,12.0 C 22.0,6.47715 17.5228,2.0 12.0,2.0 C 6.47715,2.0 2.0,6.47715 2.0,12.0 C 2.0,17.5228 6.47715,22.0 12.0,22.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Search" to
                    listOf(
                        PackPath("M 17.0,17.0 L 21.0,21.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 3.0,11.0 C 3.0,15.4183 6.58172,19.0 11.0,19.0 C 13.213,19.0 15.2161,18.1015 16.6644,16.6493 C 18.1077,15.2022 19.0,13.2053 19.0,11.0 C 19.0,6.58172 15.4183,3.0 11.0,3.0 C 6.58172,3.0 3.0,6.58172 3.0,11.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Settings" to
                    listOf(
                        PackPath("M 12.0,15.0 C 13.6569,15.0 15.0,13.6569 15.0,12.0 C 15.0,10.3431 13.6569,9.0 12.0,9.0 C 10.3431,9.0 9.0,10.3431 9.0,12.0 C 9.0,13.6569 10.3431,15.0 12.0,15.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 19.6224,10.3954 L 18.5247,7.7448 L 20.0,6.0 L 18.0,4.0 L 16.2647,5.48295 L 13.5578,4.36974 L 12.9353,2.0 L 10.981,2.0 L 10.3491,4.40113 L 7.70441,5.51596 L 6.0,4.0 L 4.0,6.0 L 5.45337,7.78885 L 4.3725,10.4463 L 2.0,11.0 L 2.0,13.0 L 4.40111,13.6555 L 5.51575,16.2997 L 4.0,18.0 L 6.0,20.0 L 7.79116,18.5403 L 10.397,19.6123 L 11.0,22.0 L 13.0,22.0 L 13.6045,19.6132 L 16.2551,18.5155 C 16.6969,18.8313 18.0,20.0 18.0,20.0 L 20.0,18.0 L 18.5159,16.2494 L 19.6139,13.598 L 21.9999,12.9772 L 22.0,11.0 L 19.6224,10.3954", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Share" to
                    listOf(
                        PackPath("M 20.0,13.0 L 20.0,19.0 C 20.0,20.1046 19.1046,21.0 18.0,21.0 L 6.0,21.0 C 4.89543,21.0 4.0,20.1046 4.0,19.0 L 4.0,13.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,15.0 L 12.0,3.0 L 8.5,6.5 M 12.0,3.0 L 15.5,6.5", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "ShortText" to
                    listOf(
                        PackPath("M 19.0,7.0 L 19.0,5.0 L 5.0,5.0 L 5.0,7.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,5.0 L 12.0,19.0 L 10.0,19.0 M 12.0,19.0 L 14.0,19.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "SkipNext" to
                    listOf(
                        PackPath("M 18.0,7.0 L 18.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 6.97179,5.2672 C 6.57832,4.95657 6.0,5.23682 6.0,5.73813 L 6.0,18.2619 C 6.0,18.7632 6.57832,19.0434 6.97179,18.7328 L 14.9035,12.4709 C 15.2078,12.2307 15.2078,11.7693 14.9035,11.5291 L 6.97179,5.2672", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "SkipPrevious" to
                    listOf(
                        PackPath("M 6.0,7.0 L 6.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 17.0282,5.2672 C 17.4217,4.95657 18.0,5.23682 18.0,5.73813 L 18.0,18.2619 C 18.0,18.7632 17.4217,19.0434 17.0282,18.7328 L 9.09651,12.4709 C 8.79223,12.2307 8.79223,11.7693 9.09651,11.5291 L 17.0282,5.2672", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "SmartDisplay" to
                    listOf(
                        PackPath("M 2.0,20.0 L 2.0,9.0 C 2.0,7.89543 2.89543,7.0 4.0,7.0 L 20.0,7.0 C 21.1046,7.0 22.0,7.89543 22.0,9.0 L 22.0,20.0 C 22.0,21.1046 21.1046,22.0 20.0,22.0 L 4.0,22.0 C 2.89543,22.0 2.0,21.1046 2.0,20.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 8.5,2.5 L 12.0,6.0 L 15.5,2.5", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "SmartToy" to
                    listOf(
                        PackPath("M 3.0,12.0 C 9.26752,12.0 12.0,9.36306 12.0,3.0 C 12.0,9.36306 14.7134,12.0 21.0,12.0 C 14.7134,12.0 12.0,14.7134 12.0,21.0 C 12.0,14.7134 9.26752,12.0 3.0,12.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Speed" to
                    listOf(
                        PackPath("M 15.0,15.8 C 15.0,14.0327 12.0,11.0 12.0,11.0 C 12.0,11.0 9.0,14.0327 9.0,15.8 C 9.0,17.5673 10.3431,19.0 12.0,19.0 C 13.6569,19.0 15.0,17.5673 15.0,15.8", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,4.0 L 12.0,8.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 3.5,7.5 L 6.5,10.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 17.5,10.5 L 20.5,7.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 2.0,17.0 L 6.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 18.0,17.0 L 22.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "SportsEsports" to
                    listOf(
                        PackPath("M 17.5,17.5 C 20.0,21.0 23.9486,18.4151 23.0,15.0 C 21.5753,9.87113 20.8001,7.01556 20.3969,5.50793 C 20.1597,4.62136 19.3562,4.0 18.4384,4.0 L 5.56155,4.0 C 4.64382,4.0 3.844,4.62481 3.62085,5.515 C 2.7815,8.86349 2.0326,11.8016 1.14415,15.0 C 0.195501,18.4151 4.14415,21.0 6.64415,17.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 18.0,8.5 L 18.0111,8.51", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 16.49,7.0 L 16.5011,7.01", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 16.49,10.0 L 16.5011,10.01", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 15.0,8.5 L 15.0111,8.51", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 7.0,7.0 L 7.0,10.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 5.5,8.5 L 8.5,8.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 8.0,16.0 C 9.10457,16.0 10.0,15.1046 10.0,14.0 C 10.0,12.8954 9.10457,12.0 8.0,12.0 C 6.89543,12.0 6.0,12.8954 6.0,14.0 C 6.0,15.1046 6.89543,16.0 8.0,16.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 16.0,16.0 C 17.1046,16.0 18.0,15.1046 18.0,14.0 C 18.0,12.8954 17.1046,12.0 16.0,12.0 C 14.8954,12.0 14.0,12.8954 14.0,14.0 C 14.0,15.1046 14.8954,16.0 16.0,16.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Star" to
                    listOf(
                        PackPath("M 8.58737,8.23597 L 11.1849,3.00376 C 11.5183,2.33208 12.4817,2.33208 12.8151,3.00376 L 15.4126,8.23597 L 21.2215,9.08017 C 21.9668,9.18848 22.2638,10.0994 21.7243,10.6219 L 17.5217,14.6918 L 18.5135,20.4414 C 18.6409,21.1798 17.8614,21.7428 17.1945,21.3941 L 12.0,18.678 L 6.80547,21.3941 C 6.1386,21.7428 5.35909,21.1798 5.48645,20.4414 L 6.47825,14.6918 L 2.27575,10.6219 C 1.73617,10.0994 2.03322,9.18848 2.77852,9.08017 L 8.58737,8.23597", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "StarBorder" to
                    listOf(
                        PackPath("M 8.58737,8.23597 L 11.1849,3.00376 C 11.5183,2.33208 12.4817,2.33208 12.8151,3.00376 L 15.4126,8.23597 L 21.2215,9.08017 C 21.9668,9.18848 22.2638,10.0994 21.7243,10.6219 L 17.5217,14.6918 L 18.5135,20.4414 C 18.6409,21.1798 17.8614,21.7428 17.1945,21.3941 L 12.0,18.678 L 6.80547,21.3941 C 6.1386,21.7428 5.35909,21.1798 5.48645,20.4414 L 6.47825,14.6918 L 2.27575,10.6219 C 1.73617,10.0994 2.03322,9.18848 2.77852,9.08017 L 8.58737,8.23597", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "StayCurrentPortrait" to
                    listOf(
                        PackPath("M 12.0,16.01 L 12.01,15.9989", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 7.0,19.4 L 7.0,4.6 C 7.0,4.26863 7.26863,4.0 7.6,4.0 L 16.4,4.0 C 16.7314,4.0 17.0,4.26863 17.0,4.6 L 17.0,19.4 C 17.0,19.7314 16.7314,20.0 16.4,20.0 L 7.6,20.0 C 7.26863,20.0 7.0,19.7314 7.0,19.4", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Stop" to
                    listOf(
                        PackPath("M 21.0,3.6 L 21.0,20.4 C 21.0,20.7314 20.7314,21.0 20.4,21.0 L 3.6,21.0 C 3.26863,21.0 3.0,20.7314 3.0,20.4 L 3.0,3.6 C 3.0,3.26863 3.26863,3.0 3.6,3.0 L 20.4,3.0 C 20.7314,3.0 21.0,3.26863 21.0,3.6", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Subscriptions" to
                    listOf(
                        PackPath("M 2.0,11.0 L 16.0,11.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 2.0,17.0 L 13.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 2.0,5.0 L 20.0,5.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 20.0,18.5 C 20.0,19.3284 19.3284,20.0 18.5,20.0 C 17.6716,20.0 17.0,19.3284 17.0,18.5 C 17.0,17.6716 17.6716,17.0 18.5,17.0 C 19.3284,17.0 20.0,17.6716 20.0,18.5 L 20.0,10.6 C 20.0,10.2686 20.2686,10.0 20.6,10.0 L 22.0,10.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Subtitles" to
                    listOf(
                        PackPath("M 1.0,15.0 L 1.0,9.0 C 1.0,5.68629 3.68629,3.0 7.0,3.0 L 17.0,3.0 C 20.3137,3.0 23.0,5.68629 23.0,9.0 L 23.0,15.0 C 23.0,18.3137 20.3137,21.0 17.0,21.0 L 7.0,21.0 C 3.68629,21.0 1.0,18.3137 1.0,15.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 10.5,10.0 L 10.3284,9.82843 C 9.79799,9.29799 9.07857,9.0 8.32843,9.0 L 8.32843,9.0 C 6.76633,9.0 5.5,10.2663 5.5,11.8284 L 5.5,12.1716 C 5.5,13.7337 6.76633,15.0 8.32843,15.0 L 8.32843,15.0 C 9.07857,15.0 9.79799,14.702 10.3284,14.1716 L 10.5,14.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 18.5,10.0 L 18.3284,9.82843 C 17.798,9.29799 17.0786,9.0 16.3284,9.0 L 16.3284,9.0 C 14.7663,9.0 13.5,10.2663 13.5,11.8284 L 13.5,12.1716 C 13.5,13.7337 14.7663,15.0 16.3284,15.0 L 16.3284,15.0 C 17.0786,15.0 17.798,14.702 18.3284,14.1716 L 18.5,14.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "SwapVert" to
                    listOf(
                        PackPath("M 17.0,20.0 L 17.0,4.0 L 20.0,7.0 M 17.0,4.0 L 14.0,7.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 7.0,4.0 L 7.0,20.0 L 10.0,17.0 M 7.0,20.0 L 4.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Swipe" to
                    listOf(
                        PackPath("M 10.0,12.0 C 10.0,15.3137 12.6863,18.0 16.0,18.0 C 19.3137,18.0 22.0,15.3137 22.0,12.0 C 22.0,8.68629 19.3137,6.0 16.0,6.0 C 12.6863,6.0 10.0,8.68629 10.0,12.0 L 2.0,12.0 L 5.0,9.0 M 2.0,12.0 L 5.0,15.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "SwipeVertical" to
                    listOf(
                        PackPath("M 12.0,10.0 C 8.68629,10.0 6.0,12.6863 6.0,16.0 C 6.0,19.3137 8.68629,22.0 12.0,22.0 C 15.3137,22.0 18.0,19.3137 18.0,16.0 C 18.0,12.6863 15.3137,10.0 12.0,10.0 L 12.0,2.0 L 15.0,5.0 M 12.0,2.0 L 9.0,5.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "SystemUpdateAlt" to
                    listOf(
                        PackPath("M 21.8883,13.5 C 21.1645,18.3113 17.013,22.0 12.0,22.0 C 6.47715,22.0 2.0,17.5228 2.0,12.0 C 2.0,6.47715 6.47715,2.0 12.0,2.0 C 16.1006,2.0 19.6248,4.46819 21.1679,8.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 17.0,8.0 L 21.4,8.0 C 21.7314,8.0 22.0,7.73137 22.0,7.4 L 22.0,3.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Tab" to
                    listOf(
                        PackPath("M 3.6,3.0 L 20.4,3.0 C 20.7314,3.0 21.0,3.26863 21.0,3.6 L 21.0,20.4 C 21.0,20.7314 20.7314,21.0 20.4,21.0 L 3.6,21.0 C 3.26863,21.0 3.0,20.7314 3.0,20.4 L 3.0,3.6 C 3.0,3.26863 3.26863,3.0 3.6,3.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 9.75,9.75 L 9.75,21.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 3.0,9.75 L 21.0,9.75", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "TextFields" to
                    listOf(
                        PackPath("M 7.0,16.2485 C 7.0,16.0894 6.93679,15.9368 6.82426,15.8243 L 3.17574,12.1757 C 3.06321,12.0632 3.0,11.9106 3.0,11.7515 L 3.0,4.0 C 3.0,2.89543 3.89543,2.0 5.0,2.0 L 12.0,2.0 L 19.0,2.0 C 20.1046,2.0 21.0,2.89543 21.0,4.0 L 21.0,11.7515 C 21.0,11.9106 20.9368,12.0632 20.8243,12.1757 L 17.1757,15.8243 C 17.0632,15.9368 17.0,16.0894 17.0,16.2485 L 17.0,20.0 C 17.0,21.1046 16.1046,22.0 15.0,22.0 L 9.0,22.0 C 7.89543,22.0 7.0,21.1046 7.0,20.0 L 7.0,16.2485", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 9.5,11.5 L 10.0,10.4 M 14.5,11.5 L 14.0,10.4 L 12.0,6.0 L 10.0,10.4 M 14.0,10.4 L 10.0,10.4", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "ThumbDown" to
                    listOf(
                        PackPath("M 16.4724,3.5 L 4.1,3.5 C 3.76863,3.5 3.5,3.76863 3.5,4.1 L 3.5,13.9 C 3.5,14.2314 3.76863,14.5 4.1,14.5 L 6.86762,14.5 C 7.57015,14.5 8.22116,14.8686 8.5826,15.471 L 11.293,19.9884 C 11.8779,20.9631 13.2554,21.0558 13.9655,20.1681 C 14.3002,19.7497 14.4081,19.1937 14.2541,18.6804 L 13.2317,15.2724 C 13.1162,14.8874 13.4045,14.5 13.8064,14.5 L 18.3815,14.5 C 19.7002,14.5 20.658,13.246 20.311,11.9738 L 18.4019,4.97376 C 18.1646,4.10364 17.3743,3.5 16.4724,3.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 7.0,14.5 L 7.0,3.5", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "ThumbUp" to
                    listOf(
                        PackPath("M 16.4724,20.0 L 4.1,20.0 C 3.76863,20.0 3.5,19.7314 3.5,19.4 L 3.5,9.6 C 3.5,9.26863 3.76863,9.0 4.1,9.0 L 6.86762,9.0 C 7.57015,9.0 8.22116,8.6314 8.5826,8.02899 L 11.293,3.51161 C 11.8779,2.53688 13.2554,2.44422 13.9655,3.33186 C 14.3002,3.75025 14.4081,4.30635 14.2541,4.81956 L 13.2317,8.22759 C 13.1162,8.61256 13.4045,9.0 13.8064,9.0 L 18.3815,9.0 C 19.7002,9.0 20.658,10.254 20.311,11.5262 L 18.4019,18.5262 C 18.1646,19.3964 17.3743,20.0 16.4724,20.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 7.0,20.0 L 7.0,9.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Timer" to
                    listOf(
                        PackPath("M 9.0,2.0 L 15.0,2.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,10.0 L 12.0,14.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,22.0 C 16.4183,22.0 20.0,18.4183 20.0,14.0 C 20.0,9.58172 16.4183,6.0 12.0,6.0 C 7.58172,6.0 4.0,9.58172 4.0,14.0 C 4.0,18.4183 7.58172,22.0 12.0,22.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Upload" to
                    listOf(
                        PackPath("M 6.0,20.0 L 18.0,20.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,16.0 L 12.0,4.0 L 15.5,7.5 M 12.0,4.0 L 8.5,7.5", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "VerticalAlignBottom" to
                    listOf(
                        PackPath("M 4.0,8.00001 L 4.01,8.01112", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 4.0,4.00001 L 4.01,4.01112", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 8.0,4.00001 L 8.01,4.01112", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,4.00001 L 12.01,4.01112", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 16.0,4.00001 L 16.01,4.01112", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 20.0,4.00001 L 20.01,4.01112", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 20.0,8.00001 L 20.01,8.01112", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 4.0,12.0 L 4.0,20.0 L 20.0,20.0 L 20.0,12.0 L 4.0,12.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "VideoCall" to
                    listOf(
                        PackPath("M 15.0,12.0 L 15.0,16.4 C 15.0,16.7314 14.7314,17.0 14.4,17.0 L 3.6,17.0 C 3.26863,17.0 3.0,16.7314 3.0,16.4 L 3.0,7.6 C 3.0,7.26863 3.26863,7.0 3.6,7.0 L 14.4,7.0 C 14.7314,7.0 15.0,7.26863 15.0,7.6 L 15.0,12.0 L 20.0159,7.82009 C 20.4067,7.49443 21.0,7.77232 21.0,8.28103 L 21.0,15.719 C 21.0,16.2277 20.4067,16.5056 20.0159,16.1799 L 15.0,12.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "VideoLibrary" to
                    listOf(
                        PackPath("M 21.0,7.6 L 21.0,20.4 C 21.0,20.7314 20.7314,21.0 20.4,21.0 L 7.6,21.0 C 7.26863,21.0 7.0,20.7314 7.0,20.4 L 7.0,7.6 C 7.0,7.26863 7.26863,7.0 7.6,7.0 L 20.4,7.0 C 20.7314,7.0 21.0,7.26863 21.0,7.6", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 18.0,4.0 L 4.6,4.0 C 4.26863,4.0 4.0,4.26863 4.0,4.6 L 4.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.9087,11.5452 C 12.5088,11.3053 12.0,11.5933 12.0,12.0597 L 12.0,15.9403 C 12.0,16.4067 12.5088,16.6947 12.9087,16.4548 L 16.1425,14.5145 C 16.5309,14.2815 16.5309,13.7185 16.1425,13.4855 L 12.9087,11.5452", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "Visibility" to
                    listOf(
                        PackPath("M 3.0,13.0 C 6.6,5.0 17.4,5.0 21.0,13.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,17.0 C 10.3431,17.0 9.0,15.6569 9.0,14.0 C 9.0,12.3431 10.3431,11.0 12.0,11.0 C 13.6569,11.0 15.0,12.3431 15.0,14.0 C 15.0,15.6569 13.6569,17.0 12.0,17.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "VisibilityOff" to
                    listOf(
                        PackPath("M 19.5,16.0 L 17.0248,12.6038", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,17.5 L 12.0,14.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 4.5,16.0 L 6.96895,12.6124", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 3.0,8.0 C 6.6,16.0 17.4,16.0 21.0,8.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "VolumeDown" to
                    listOf(
                        PackPath("M 19.5,7.5 C 19.5,7.5 21.0,9.0 21.0,11.5 C 21.0,14.0 19.5,15.5 19.5,15.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 2.0,13.8571 L 2.0,10.1429 C 2.0,9.03829 2.89543,8.14286 4.0,8.14286 L 6.9,8.14286 C 7.09569,8.14286 7.28708,8.08544 7.45046,7.97772 L 13.4495,4.02228 C 14.1144,3.5839 15.0,4.06075 15.0,4.85714 L 15.0,19.1429 C 15.0,19.9392 14.1144,20.4161 13.4495,19.9777 L 7.45046,16.0223 C 7.28708,15.9146 7.09569,15.8571 6.9,15.8571 L 4.0,15.8571 C 2.89543,15.8571 2.0,14.9617 2.0,13.8571", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "VolumeUp" to
                    listOf(
                        PackPath("M 1.0,13.8571 L 1.0,10.1429 C 1.0,9.03829 1.89543,8.14286 3.0,8.14286 L 5.9,8.14286 C 6.09569,8.14286 6.28708,8.08544 6.45046,7.97772 L 12.4495,4.02228 C 13.1144,3.5839 14.0,4.06075 14.0,4.85714 L 14.0,19.1429 C 14.0,19.9392 13.1144,20.4161 12.4495,19.9777 L 6.45046,16.0223 C 6.28708,15.9146 6.09569,15.8571 5.9,15.8571 L 3.0,15.8571 C 1.89543,15.8571 1.0,14.9617 1.0,13.8571", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 17.5,7.5 C 17.5,7.5 19.0,9.0 19.0,11.5 C 19.0,14.0 17.5,15.5 17.5,15.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 20.5,4.5 C 20.5,4.5 23.0,7.0 23.0,11.5 C 23.0,16.0 20.5,18.5 20.5,18.5", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "WebStories" to
                    listOf(
                        PackPath("M 6.0,6.0 L 18.0,6.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 6.0,10.0 L 18.0,10.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 13.0,14.0 L 18.0,14.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 13.0,18.0 L 18.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 2.0,21.4 L 2.0,2.6 C 2.0,2.26863 2.26863,2.0 2.6,2.0 L 21.4,2.0 C 21.7314,2.0 22.0,2.26863 22.0,2.6 L 22.0,21.4 C 22.0,21.7314 21.7314,22.0 21.4,22.0 L 2.6,22.0 C 2.26863,22.0 2.0,21.7314 2.0,21.4", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 6.0,18.0 L 6.0,14.0 L 9.0,14.0 L 9.0,18.0 L 6.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "download" to
                    listOf(
                        PackPath("M 6.0,20.0 L 18.0,20.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,4.0 L 12.0,16.0 L 15.5,12.5 M 12.0,16.0 L 8.5,12.5", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "dual_screen" to
                    listOf(
                        PackPath("M 10.0,12.0 L 2.0,12.0 L 5.5,8.5 M 2.0,12.0 L 5.5,15.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 14.0,12.0 L 22.0,12.0 L 18.5,8.5 M 22.0,12.0 L 18.5,15.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 10.0,21.0 L 10.0,3.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 14.0,21.0 L 14.0,3.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "splitscreen_bottom" to
                    listOf(
                        PackPath("M 12.0,14.0 L 12.0,22.0 L 15.5,18.5 M 12.0,22.0 L 8.5,18.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 12.0,10.0 L 12.0,2.0 L 15.5,5.5 M 12.0,2.0 L 8.5,5.5", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 3.0,14.0 L 21.0,14.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 3.0,10.0 L 21.0,10.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "touch_double" to
                    listOf(
                        PackPath("M 19.5027,9.96958 C 20.7073,10.4588 20.6154,12.1941 19.3658,12.5533 L 13.0605,14.3658 L 10.1807,20.2606 C 9.60996,21.4288 7.88499,21.218 7.6124,19.9468 L 4.67677,6.25646 C 4.44638,5.18204 5.5121,4.2878 6.53019,4.70126 L 19.5027,9.96958", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "touch_long" to
                    listOf(
                        PackPath("M 19.5027,9.96958 C 20.7073,10.4588 20.6154,12.1941 19.3658,12.5533 L 13.0605,14.3658 L 10.1807,20.2606 C 9.60996,21.4288 7.88499,21.218 7.6124,19.9468 L 4.67677,6.25646 C 4.44638,5.18204 5.5121,4.2878 6.53019,4.70126 L 19.5027,9.96958", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
                "video_template" to
                    listOf(
                        PackPath("M 4.0,21.4 L 4.0,2.6 C 4.0,2.26863 4.26863,2.0 4.6,2.0 L 16.2515,2.0 C 16.4106,2.0 16.5632,2.06321 16.6757,2.17574 L 19.8243,5.32426 C 19.9368,5.43679 20.0,5.5894 20.0,5.74853 L 20.0,21.4 C 20.0,21.7314 19.7314,22.0 19.4,22.0 L 4.6,22.0 C 4.26863,22.0 4.0,21.7314 4.0,21.4", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 8.0,10.0 L 16.0,10.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 8.0,18.0 L 16.0,18.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 8.0,14.0 L 12.0,14.0", fill = false, stroke = true, strokeWidth = 1.5f),
                        PackPath("M 16.0,2.0 L 16.0,5.4 C 16.0,5.73137 16.2686,6.0 16.6,6.0 L 20.0,6.0", fill = false, stroke = true, strokeWidth = 1.5f),
                    ),
            ),
    )

internal val PhosphorPackData: PackData =
    PackData(
        viewport = 256f,
        defaultStroke = 16f,
        icons =
            mapOf(
                "Add" to
                    listOf(
                        PackPath("M 40.0,128.0 L 216.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,40.0 L 128.0,216.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "ArrowBack" to
                    listOf(
                        PackPath("M 112.0,56.0 L 40.0,128.0 L 112.0,200.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 216.0,128.0 L 40.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "ArrowDropDown" to
                    listOf(
                        PackPath("M 208.0,96.0 L 128.0,176.0 L 48.0,96.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "AutoDelete" to
                    listOf(
                        PackPath("M 200.0,56.0 L 200.0,208.0 A 8.0,8.0 0.0 0,1 192.0,216.0 L 64.0,216.0 A 8.0,8.0 0.0 0,1 56.0,208.0 L 56.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 168.0,56.0 L 168.0,40.0 A 16.0,16.0 0.0 0,0 152.0,24.0 L 104.0,24.0 A 16.0,16.0 0.0 0,0 88.0,40.0 L 88.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 216.0,56.0 L 40.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 104.0,104.0 L 104.0,168.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 152.0,104.0 L 152.0,168.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Backup" to
                    listOf(
                        PackPath("M 176.0,128.0 L 224.0,128.0 A 8.0,8.0 0.0 0,1 232.0,136.0 L 232.0,200.0 A 8.0,8.0 0.0 0,1 224.0,208.0 L 32.0,208.0 A 8.0,8.0 0.0 0,1 24.0,200.0 L 24.0,136.0 A 8.0,8.0 0.0 0,1 32.0,128.0 L 80.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 80.0,72.0 L 128.0,24.0 L 176.0,72.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,128.0 L 128.0,24.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "BorderStyle" to
                    listOf(
                        PackPath("M 184.0,40.0 L 208.0,40.0 A 8.0,8.0 0.0 0,1 216.0,48.0 L 216.0,72.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 184.0,216.0 L 208.0,216.0 A 8.0,8.0 0.0 0,0 216.0,208.0 L 216.0,184.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 72.0,216.0 L 48.0,216.0 A 8.0,8.0 0.0 0,1 40.0,208.0 L 40.0,184.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 72.0,40.0 L 48.0,40.0 A 8.0,8.0 0.0 0,0 40.0,48.0 L 40.0,72.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 144.0,40.0 L 112.0,40.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 112.0,216.0 L 144.0,216.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 216.0,144.0 L 216.0,112.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,112.0 L 40.0,144.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Brightness7" to
                    listOf(
                        PackPath("M 128.0,40.0 L 128.0,16.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 64.0,64.0 L 48.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 64.0,192.0 L 48.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 192.0,64.0 L 208.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 192.0,192.0 L 208.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,128.0 L 16.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,216.0 L 128.0,240.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 216.0,128.0 L 240.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 72.0,128.0 A 56.0,56.0 0.0 1,0 184.0,128.0 A 56.0,56.0 0.0 1,0 72.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "BrightnessAuto" to
                    listOf(
                        PackPath("M 128.0,40.0 L 128.0,16.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 64.0,64.0 L 48.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 64.0,192.0 L 48.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 192.0,64.0 L 208.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 192.0,192.0 L 208.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,128.0 L 16.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,216.0 L 128.0,240.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 216.0,128.0 L 240.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 72.0,128.0 A 56.0,56.0 0.0 1,0 184.0,128.0 A 56.0,56.0 0.0 1,0 72.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "BrightnessHigh" to
                    listOf(
                        PackPath("M 128.0,40.0 L 128.0,16.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 64.0,64.0 L 48.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 64.0,192.0 L 48.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 192.0,64.0 L 208.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 192.0,192.0 L 208.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,128.0 L 16.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,216.0 L 128.0,240.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 216.0,128.0 L 240.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 72.0,128.0 A 56.0,56.0 0.0 1,0 184.0,128.0 A 56.0,56.0 0.0 1,0 72.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Chat" to
                    listOf(
                        PackPath("M 45.15,230.11 A 8.0,8.0 0.0 0,1 32.0,224.0 L 32.0,64.0 A 8.0,8.0 0.0 0,1 40.0,56.0 L 216.0,56.0 A 8.0,8.0 0.0 0,1 224.0,64.0 L 224.0,192.0 A 8.0,8.0 0.0 0,1 216.0,200.0 L 80.0,200.0 L 45.15,230.11", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Check" to
                    listOf(
                        PackPath("M 40.0,144.0 L 96.0,200.0 L 224.0,72.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "CheckCircle" to
                    listOf(
                        PackPath("M 88.0,136.0 L 112.0,160.0 L 168.0,104.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,128.0 A 96.0,96.0 0.0 1,0 224.0,128.0 A 96.0,96.0 0.0 1,0 32.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "ChevronLeft" to
                    listOf(
                        PackPath("M 160.0,208.0 L 80.0,128.0 L 160.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "ChevronRight" to
                    listOf(
                        PackPath("M 96.0,48.0 L 176.0,128.0 L 96.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Close" to
                    listOf(
                        PackPath("M 200.0,56.0 L 56.0,200.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 200.0,200.0 L 56.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "ClosedCaption" to
                    listOf(
                        PackPath("M 112.0,155.72 A 32.0,32.0 0.0 1,1 112.0,100.28", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 192.0,155.72 A 32.0,32.0 0.0 1,1 192.0,100.28", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,56.0 L 224.0,56.0 A 8.0,8.0 0.0 0,1 232.0,64.0 L 232.0,192.0 A 8.0,8.0 0.0 0,1 224.0,200.0 L 32.0,200.0 A 8.0,8.0 0.0 0,1 24.0,192.0 L 24.0,64.0 A 8.0,8.0 0.0 0,1 32.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Code" to
                    listOf(
                        PackPath("M 64.0,88.0 L 16.0,128.0 L 64.0,168.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 192.0,88.0 L 240.0,128.0 L 192.0,168.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 160.0,40.0 L 96.0,216.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Contrast" to
                    listOf(
                        PackPath("M 128.0,32.0 L 128.0,224.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 192.0,56.45 L 192.0,199.55", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 160.0,37.47 L 160.0,218.53", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,128.0 A 96.0,96.0 0.0 1,0 224.0,128.0 A 96.0,96.0 0.0 1,0 32.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Copyright" to
                    listOf(
                        PackPath("M 160.0,152.0 A 40.0,40.0 0.0 1,1 160.0,104.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,128.0 A 96.0,96.0 0.0 1,0 224.0,128.0 A 96.0,96.0 0.0 1,0 32.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Dashboard" to
                    listOf(
                        PackPath("M 24.0,176.0 L 24.0,153.13 C 24.0,95.65 70.15,48.2 127.63,48.0 A 104.0,104.0 0.0 0,1 232.0,152.0 L 232.0,176.0 A 8.0,8.0 0.0 0,1 224.0,184.0 L 32.0,184.0 A 8.0,8.0 0.0 0,1 24.0,176.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,48.0 L 128.0,80.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 104.0,184.0 L 168.0,96.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 200.0,136.0 L 230.78,136.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 25.39,136.0 L 56.0,136.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Delete" to
                    listOf(
                        PackPath("M 200.0,56.0 L 200.0,208.0 A 8.0,8.0 0.0 0,1 192.0,216.0 L 64.0,216.0 A 8.0,8.0 0.0 0,1 56.0,208.0 L 56.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 168.0,56.0 L 168.0,40.0 A 16.0,16.0 0.0 0,0 152.0,24.0 L 104.0,24.0 A 16.0,16.0 0.0 0,0 88.0,40.0 L 88.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 216.0,56.0 L 40.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 104.0,104.0 L 104.0,168.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 152.0,104.0 L 152.0,168.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "DeleteSweep" to
                    listOf(
                        PackPath("M 200.0,56.0 L 200.0,208.0 A 8.0,8.0 0.0 0,1 192.0,216.0 L 64.0,216.0 A 8.0,8.0 0.0 0,1 56.0,208.0 L 56.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 168.0,56.0 L 168.0,40.0 A 16.0,16.0 0.0 0,0 152.0,24.0 L 104.0,24.0 A 16.0,16.0 0.0 0,0 88.0,40.0 L 88.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 216.0,56.0 L 40.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 104.0,104.0 L 104.0,168.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 152.0,104.0 L 152.0,168.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "DoneAll" to
                    listOf(
                        PackPath("M 16.0,130.29 L 54.4,168.0 L 144.0,80.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 125.96,144.0 L 150.4,168.0 L 240.0,80.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Download" to
                    listOf(
                        PackPath("M 184.0,128.0 L 224.0,128.0 A 8.0,8.0 0.0 0,1 232.0,136.0 L 232.0,200.0 A 8.0,8.0 0.0 0,1 224.0,208.0 L 32.0,208.0 A 8.0,8.0 0.0 0,1 24.0,200.0 L 24.0,136.0 A 8.0,8.0 0.0 0,1 32.0,128.0 L 72.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 80.0,80.0 L 128.0,128.0 L 176.0,80.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,24.0 L 128.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "DragIndicator" to
                    listOf(
                    ),
                "ExpandLess" to
                    listOf(
                        PackPath("M 48.0,160.0 L 128.0,80.0 L 208.0,160.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "ExpandMore" to
                    listOf(
                        PackPath("M 208.0,96.0 L 128.0,176.0 L 48.0,96.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Extension" to
                    listOf(
                        PackPath("M 64.0,216.0 A 8.0,8.0 0.0 0,1 56.0,208.0 L 56.0,165.31 A 28.0,28.0 0.0 1,1 56.0,114.69 L 56.0,72.0 A 8.0,8.0 0.0 0,1 64.0,64.0 L 110.69,64.0 A 28.0,28.0 0.0 1,1 161.3,64.0 L 208.0,64.0 A 8.0,8.0 0.0 0,1 216.0,72.0 L 216.0,114.69 A 28.0,28.0 0.0 1,0 216.0,165.31 L 216.0,208.0 A 8.0,8.0 0.0 0,1 208.0,216.0 L 64.0,216.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "FastForward" to
                    listOf(
                        PackPath("M 40.0,71.85 L 40.0,184.14999999999998 A 7.91,7.91 0.0 0,0 52.18,190.73999999999998 L 140.37,134.58999999999997 A 7.8,7.8 0.0 0,0 140.37,121.40999999999997 L 52.18,65.26 A 7.91,7.91 0.0 0,0 40.0,71.85", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 144.0,71.85 L 144.0,184.14999999999998 A 7.91,7.91 0.0 0,0 156.18,190.73999999999998 L 244.37,134.58999999999997 A 7.8,7.8 0.0 0,0 244.37,121.40999999999997 L 156.18,65.26 A 7.91,7.91 0.0 0,0 144.0,71.85", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "FastRewind" to
                    listOf(
                        PackPath("M 224.0,71.85 L 224.0,184.14999999999998 A 7.91,7.91 0.0 0,1 211.82,190.73999999999998 L 123.63,134.58999999999997 A 7.8,7.8 0.0 0,1 123.63,121.40999999999997 L 211.82,65.25999999999996 A 7.91,7.91 0.0 0,1 224.0,71.85", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 120.0,71.85 L 120.0,184.14999999999998 A 7.91,7.91 0.0 0,1 107.82,190.73999999999998 L 19.63,134.59 A 7.8,7.8 0.0 0,1 19.63,121.41 L 107.82,65.25999999999999 A 7.91,7.91 0.0 0,1 120.0,71.85", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "FormatSize" to
                    listOf(
                        PackPath("M 232.0,192.0 L 232.0,132.0 C 232.0,116.53999999999999 217.67,104.0 200.0,104.0 C 190.44,104.0 181.86,106.18 176.0,112.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 144.0,192.0 L 80.0,56.0 L 16.0,192.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 125.18,152.0 L 34.82,152.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 168.0,164.0 A 32.0,28.0 0.0 1,0 232.0,164.0 A 32.0,28.0 0.0 1,0 168.0,164.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Forward10" to
                    listOf(
                        PackPath("M 40.0,71.85 L 40.0,184.14999999999998 A 7.91,7.91 0.0 0,0 52.18,190.73999999999998 L 140.37,134.58999999999997 A 7.8,7.8 0.0 0,0 140.37,121.40999999999997 L 52.18,65.26 A 7.91,7.91 0.0 0,0 40.0,71.85", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 144.0,71.85 L 144.0,184.14999999999998 A 7.91,7.91 0.0 0,0 156.18,190.73999999999998 L 244.37,134.58999999999997 A 7.8,7.8 0.0 0,0 244.37,121.40999999999997 L 156.18,65.26 A 7.91,7.91 0.0 0,0 144.0,71.85", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Forward30" to
                    listOf(
                        PackPath("M 40.0,71.85 L 40.0,184.14999999999998 A 7.91,7.91 0.0 0,0 52.18,190.73999999999998 L 140.37,134.58999999999997 A 7.8,7.8 0.0 0,0 140.37,121.40999999999997 L 52.18,65.26 A 7.91,7.91 0.0 0,0 40.0,71.85", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 144.0,71.85 L 144.0,184.14999999999998 A 7.91,7.91 0.0 0,0 156.18,190.73999999999998 L 244.37,134.58999999999997 A 7.8,7.8 0.0 0,0 244.37,121.40999999999997 L 156.18,65.26 A 7.91,7.91 0.0 0,0 144.0,71.85", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Fullscreen" to
                    listOf(
                        PackPath("M 160.0,48.0 L 208.0,48.0 L 208.0,96.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 96.0,208.0 L 48.0,208.0 L 48.0,160.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 208.0,160.0 L 208.0,208.0 L 160.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 48.0,96.0 L 48.0,48.0 L 96.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 152.0,104.0 L 208.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 104.0,152.0 L 48.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 152.0,152.0 L 208.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 104.0,104.0 L 48.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Games" to
                    listOf(
                        PackPath("M 105.91,152.0 L 63.8,199.8 A 28.0,28.0 0.0 0,1 16.43,175.14000000000001 L 32.79,91.0 A 52.0,52.0 0.0 0,1 83.89,48.0 L 172.0,48.0 A 52.0,52.0 0.0 1,1 172.0,152.0 L 105.91,152.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 150.09,152.0 L 192.2,199.8 A 28.0,28.0 0.0 0,0 239.57,175.14000000000001 L 223.21,91.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 152.0,104.0 L 176.0,104.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 72.0,104.0 L 104.0,104.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 88.0,88.0 L 88.0,120.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Gesture" to
                    listOf(
                        PackPath("M 168.0,76.0 A 20.0,20.0 0.0 0,1 208.0,76.0 L 208.0,152.0 A 80.0,80.0 0.0 0,1 128.0,232.0 C 83.82,232.0 67.25,210.72 34.68000000000001,142.0 A 20.0,20.0 0.0 0,1 69.32000000000001,122.0 L 88.0,152.0 L 88.0,60.0 A 20.0,20.0 0.0 0,1 128.0,60.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,120.0 L 128.0,44.0 A 20.0,20.0 0.0 0,1 168.0,44.0 L 168.0,120.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "GridOn" to
                    listOf(
                        PackPath("M 128.0,48.0 L 128.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 48.0,128.0 L 208.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 56.0,48.0 L 200.0,48.0 A 8.0,8.0 0.0 0,1 208.0,56.0 L 208.0,200.0 A 8.0,8.0 0.0 0,1 200.0,208.0 L 56.0,208.0 A 8.0,8.0 0.0 0,1 48.0,200.0 L 48.0,56.0 A 8.0,8.0 0.0 0,1 56.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Groups" to
                    listOf(
                        PackPath("M 10.23,200.0 A 88.0,88.0 0.0 0,1 157.76999999999998,200.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 172.0,160.0 A 87.93,87.93 0.0 0,1 245.76999999999998,200.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 152.69,59.7 A 52.0,52.0 0.0 1,1 172.0,160.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,108.0 A 52.0,52.0 0.0 1,0 136.0,108.0 A 52.0,52.0 0.0 1,0 32.0,108.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Hd" to
                    listOf(
                        PackPath("M 152.0,176.0 L 176.0,176.0 A 48.0,48.0 0.0 0,0 176.0,80.0 L 152.0,80.0 L 152.0,176.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 120.0,80.0 L 120.0,176.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 48.0,80.0 L 48.0,176.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,48.0 L 224.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,208.0 L 224.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 48.0,128.0 L 120.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "History" to
                    listOf(
                        PackPath("M 67.6,192.0 A 88.0,88.0 0.0 1,0 65.77,65.77 C 54.0,77.69 44.28,88.93 32.0,104.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,80.0 L 128.0,128.0 L 168.0,152.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 72.0,104.0 L 32.0,104.0 L 32.0,64.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "HistoryEdu" to
                    listOf(
                        PackPath("M 128.0,88.0 A 32.0,32.0 0.0 0,1 160.0,56.0 L 232.0,56.0 L 232.0,200.0 L 160.0,200.0 A 32.0,32.0 0.0 0,0 128.0,232.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 24.0,200.0 L 96.0,200.0 A 32.0,32.0 0.0 0,1 128.0,232.0 L 128.0,88.0 A 32.0,32.0 0.0 0,0 96.0,56.0 L 24.0,56.0 L 24.0,200.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Home" to
                    listOf(
                        PackPath("M 104.0,216.0 L 104.0,152.0 L 152.0,152.0 L 152.0,216.0 L 216.0,216.0 L 216.0,120.0 A 8.0,8.0 0.0 0,0 213.66,114.34 L 133.66,34.34 A 8.0,8.0 0.0 0,0 122.34,34.34 L 42.34,114.34 A 8.0,8.0 0.0 0,0 40.0,120.0 L 40.0,216.0 L 104.0,216.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Info" to
                    listOf(
                        PackPath("M 120.0,120.0 A 8.0,8.0 0.0 0,1 128.0,128.0 L 128.0,168.0 A 8.0,8.0 0.0 0,0 136.0,176.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,128.0 A 96.0,96.0 0.0 1,0 224.0,128.0 A 96.0,96.0 0.0 1,0 32.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Keyboard" to
                    listOf(
                        PackPath("M 56.0,128.0 L 200.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 56.0,96.0 L 200.0,96.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 56.0,160.0 L 64.0,160.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 96.0,160.0 L 160.0,160.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 192.0,160.0 L 200.0,160.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,56.0 L 224.0,56.0 A 8.0,8.0 0.0 0,1 232.0,64.0 L 232.0,192.0 A 8.0,8.0 0.0 0,1 224.0,200.0 L 32.0,200.0 A 8.0,8.0 0.0 0,1 24.0,192.0 L 24.0,64.0 A 8.0,8.0 0.0 0,1 32.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "KeyboardArrowDown" to
                    listOf(
                        PackPath("M 208.0,96.0 L 128.0,176.0 L 48.0,96.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Launch" to
                    listOf(
                        PackPath("M 184.0,136.0 L 184.0,208.0 A 8.0,8.0 0.0 0,1 176.0,216.0 L 48.0,216.0 A 8.0,8.0 0.0 0,1 40.0,208.0 L 40.0,80.0 A 8.0,8.0 0.0 0,1 48.0,72.0 L 120.0,72.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 216.0,104.0 L 215.99,40.01 L 152.0,40.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 136.0,120.0 L 216.0,40.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Layers" to
                    listOf(
                        PackPath("M 32.0,176.0 L 128.0,232.0 L 224.0,176.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,128.0 L 128.0,184.0 L 224.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,80.0 L 128.0,136.0 L 224.0,80.0 L 128.0,24.0 L 32.0,80.0 L 32.0,80.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "LibraryBooks" to
                    listOf(
                        PackPath("M 217.67,205.77 L 170.85999999999999,215.77 A 8.0,8.0 0.0 0,1 161.35999999999999,209.56 L 128.18,51.8 A 8.07,8.07 0.0 0,1 134.33,42.23 L 181.14000000000001,32.23 A 8.0,8.0 0.0 0,1 190.64000000000001,38.44 L 223.82,196.2 A 8.07,8.07 0.0 0,1 217.67,205.77", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 48.0,72.0 L 112.0,72.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 48.0,184.0 L 112.0,184.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 133.16,75.48 L 195.61,62.06", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 139.79,107.04 L 202.25,93.62", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 156.39,185.94 L 218.84,172.52", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 56.0,40.0 L 104.0,40.0 A 8.0,8.0 0.0 0,1 112.0,48.0 L 112.0,208.0 A 8.0,8.0 0.0 0,1 104.0,216.0 L 56.0,216.0 A 8.0,8.0 0.0 0,1 48.0,208.0 L 48.0,48.0 A 8.0,8.0 0.0 0,1 56.0,40.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Login" to
                    listOf(
                        PackPath("M 96.0,88.0 L 136.0,128.0 L 96.0,168.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 136.0,40.0 L 200.0,40.0 L 200.0,216.0 L 136.0,216.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 24.0,128.0 L 136.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "MenuBook" to
                    listOf(
                        PackPath("M 128.0,88.0 A 32.0,32.0 0.0 0,1 160.0,56.0 L 232.0,56.0 L 232.0,200.0 L 160.0,200.0 A 32.0,32.0 0.0 0,0 128.0,232.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 24.0,200.0 L 96.0,200.0 A 32.0,32.0 0.0 0,1 128.0,232.0 L 128.0,88.0 A 32.0,32.0 0.0 0,0 96.0,56.0 L 24.0,56.0 L 24.0,200.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "MoreVert" to
                    listOf(
                    ),
                "Notifications" to
                    listOf(
                        PackPath("M 96.0,192.0 A 32.0,32.0 0.0 0,0 160.0,192.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 56.0,104.0 A 72.0,72.0 0.0 0,1 200.0,104.0 C 200.0,139.82 208.3,168.6 214.9,180.0 A 8.0,8.0 0.0 0,1 208.0,192.0 L 48.0,192.0 A 8.0,8.0 0.0 0,1 41.12,180.0 C 47.71,168.6 56.0,139.81 56.0,104.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "NotificationsOff" to
                    listOf(
                        PackPath("M 96.0,192.0 A 32.0,32.0 0.0 0,0 160.0,192.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 92.48,41.36 A 72.0,72.0 0.0 0,1 200.0,104.0 C 200.0,133.1 205.48,157.56 211.07,171.8", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 186.18,192.0 L 48.0,192.0 A 8.0,8.0 0.0 0,1 41.12,180.0 C 47.71,168.6 56.0,139.81 56.0,104.0 A 71.65,71.65 0.0 0,1 68.85,62.94", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 48.0,40.0 L 208.0,216.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Palette" to
                    listOf(
                        PackPath("M 128.0,192.0 A 24.0,24.0 0.0 0,1 152.0,168.0 L 198.21,168.0 A 24.0,24.0 0.0 0,0 221.61,149.35 A 96.48,96.48 0.0 0,0 224.0,127.17 C 223.55,74.35 179.84,31.47 127.0,32.0 A 96.0,96.0 0.0 0,0 32.0,128.0 C 32.0,169.81 58.730000000000004,201.44 96.0,214.61 A 24.0,24.0 0.0 0,0 128.0,192.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Pause" to
                    listOf(
                        PackPath("M 160.0,40.0 L 200.0,40.0 A 8.0,8.0 0.0 0,1 208.0,48.0 L 208.0,208.0 A 8.0,8.0 0.0 0,1 200.0,216.0 L 160.0,216.0 A 8.0,8.0 0.0 0,1 152.0,208.0 L 152.0,48.0 A 8.0,8.0 0.0 0,1 160.0,40.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 56.0,40.0 L 96.0,40.0 A 8.0,8.0 0.0 0,1 104.0,48.0 L 104.0,208.0 A 8.0,8.0 0.0 0,1 96.0,216.0 L 56.0,216.0 A 8.0,8.0 0.0 0,1 48.0,208.0 L 48.0,48.0 A 8.0,8.0 0.0 0,1 56.0,40.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "PlayArrow" to
                    listOf(
                        PackPath("M 72.0,39.88 L 72.0,216.12 A 8.0,8.0 0.0 0,0 84.15,222.81 L 228.23000000000002,134.69 A 7.82,7.82 0.0 0,0 228.23000000000002,121.31 L 84.15,33.19 A 8.0,8.0 0.0 0,0 72.0,39.88", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "PlayCircle" to
                    listOf(
                        PackPath("M 172.0,128.0 L 108.0,88.0 L 108.0,168.0 L 172.0,128.0 L 172.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,128.0 A 96.0,96.0 0.0 1,0 224.0,128.0 A 96.0,96.0 0.0 1,0 32.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "PlaylistPlay" to
                    listOf(
                        PackPath("M 200.0,192.0 L 200.0,112.0 L 240.0,124.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,64.0 L 216.0,64.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,128.0 L 160.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,192.0 L 112.0,192.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 152.0,192.0 A 24.0,24.0 0.0 1,0 200.0,192.0 A 24.0,24.0 0.0 1,0 152.0,192.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Public" to
                    listOf(
                        PackPath("M 168.0,128.0 C 168.0,192.0 128.0,224.0 128.0,224.0 C 128.0,224.0 88.0,192.0 88.0,128.0 C 88.0,64.0 128.0,32.0 128.0,32.0 C 128.0,32.0 168.0,64.0 168.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 37.46,96.0 L 218.54,96.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 37.46,160.0 L 218.54,160.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,128.0 A 96.0,96.0 0.0 1,0 224.0,128.0 A 96.0,96.0 0.0 1,0 32.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "QueueMusic" to
                    listOf(
                        PackPath("M 240.0,160.0 L 176.0,200.0 L 176.0,120.0 L 240.0,160.0 L 240.0,160.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,64.0 L 216.0,64.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,128.0 L 136.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,192.0 L 136.0,192.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Remove" to
                    listOf(
                        PackPath("M 40.0,128.0 L 216.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Reorder" to
                    listOf(
                        PackPath("M 112.0,176.0 L 80.0,208.0 L 48.0,176.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 144.0,80.0 L 176.0,48.0 L 208.0,80.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 80.0,48.0 L 80.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 176.0,208.0 L 176.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Repeat" to
                    listOf(
                        PackPath("M 32.0,128.0 A 64.0,64.0 0.0 0,1 96.0,64.0 L 224.0,64.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 224.0,128.0 A 64.0,64.0 0.0 0,1 160.0,192.0 L 32.0,192.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 200.0,88.0 L 224.0,64.0 L 200.0,40.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 56.0,168.0 L 32.0,192.0 L 56.0,216.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "RepeatOne" to
                    listOf(
                        PackPath("M 32.0,128.0 A 64.0,64.0 0.0 0,1 96.0,64.0 L 224.0,64.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 224.0,128.0 A 64.0,64.0 0.0 0,1 160.0,192.0 L 32.0,192.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 200.0,88.0 L 224.0,64.0 L 200.0,40.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 56.0,168.0 L 32.0,192.0 L 56.0,216.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 120.0,111.99 L 136.0,104.0 L 136.0,152.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Replay10" to
                    listOf(
                        PackPath("M 67.59,192.0 A 88.0,88.0 0.0 1,0 65.77,65.77 L 24.0,104.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 24.0,56.0 L 24.0,104.0 L 72.0,104.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Restore" to
                    listOf(
                        PackPath("M 67.6,192.0 A 88.0,88.0 0.0 1,0 65.77,65.77 C 54.0,77.69 44.28,88.93 32.0,104.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,80.0 L 128.0,128.0 L 168.0,152.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 72.0,104.0 L 32.0,104.0 L 32.0,64.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "RoundedCorner" to
                    listOf(
                        PackPath("M 184.0,40.0 L 208.0,40.0 A 8.0,8.0 0.0 0,1 216.0,48.0 L 216.0,72.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 184.0,216.0 L 208.0,216.0 A 8.0,8.0 0.0 0,0 216.0,208.0 L 216.0,184.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 72.0,216.0 L 48.0,216.0 A 8.0,8.0 0.0 0,1 40.0,208.0 L 40.0,184.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 72.0,40.0 L 48.0,40.0 A 8.0,8.0 0.0 0,0 40.0,48.0 L 40.0,72.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 144.0,40.0 L 112.0,40.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 112.0,216.0 L 144.0,216.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 216.0,144.0 L 216.0,112.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,112.0 L 40.0,144.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "RssFeed" to
                    listOf(
                        PackPath("M 56.0,136.0 A 64.0,64.0 0.0 0,1 120.0,200.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 56.0,88.0 A 112.0,112.0 0.0 0,1 168.0,200.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 56.0,40.0 A 160.0,160.0 0.0 0,1 216.0,200.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "SaveAlt" to
                    listOf(
                        PackPath("M 184.0,128.0 L 224.0,128.0 A 8.0,8.0 0.0 0,1 232.0,136.0 L 232.0,200.0 A 8.0,8.0 0.0 0,1 224.0,208.0 L 32.0,208.0 A 8.0,8.0 0.0 0,1 24.0,200.0 L 24.0,136.0 A 8.0,8.0 0.0 0,1 32.0,128.0 L 72.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 80.0,80.0 L 128.0,128.0 L 176.0,80.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,24.0 L 128.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Schedule" to
                    listOf(
                        PackPath("M 128.0,72.0 L 128.0,128.0 L 184.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,128.0 A 96.0,96.0 0.0 1,0 224.0,128.0 A 96.0,96.0 0.0 1,0 32.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Search" to
                    listOf(
                        PackPath("M 168.57,168.57 L 224.0,224.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,112.0 A 80.0,80.0 0.0 1,0 192.0,112.0 A 80.0,80.0 0.0 1,0 32.0,112.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Settings" to
                    listOf(
                        PackPath("M 130.05,206.11 C 128.71,206.11 127.36000000000001,206.11 126.05000000000001,206.11 L 94.0,224.0 A 104.61,104.61 0.0 0,1 59.89,204.8 L 59.77,168.8 C 59.06,167.68 58.39,166.55 57.77,165.39000000000001 L 25.9,147.24 A 99.15,99.15 0.0 0,1 25.9,108.78 L 57.739999999999995,90.68 C 58.38999999999999,89.53 59.059999999999995,88.39 59.739999999999995,87.27000000000001 L 59.89999999999999,51.27000000000001 A 104.58,104.58 0.0 0,1 94.0,32.0 L 126.0,49.89 C 127.34,49.89 128.69,49.89 130.0,49.89 L 162.0,32.0 A 104.61,104.61 0.0 0,1 196.11,51.2 L 196.23000000000002,87.2 C 196.94000000000003,88.32000000000001 197.61,89.45 198.23000000000002,90.61 L 230.08,108.75 A 99.15,99.15 0.0 0,1 230.08,147.21 L 198.24,165.31 C 197.59,166.46 196.92000000000002,167.6 196.24,168.72 L 196.08,204.72 A 104.58,104.58 0.0 0,1 162.0,224.0 L 130.05,206.11", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 88.0,128.0 A 40.0,40.0 0.0 1,0 168.0,128.0 A 40.0,40.0 0.0 1,0 88.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Share" to
                    listOf(
                        PackPath("M 149.09,73.3 L 90.91,110.7", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 90.91,145.3 L 149.09,182.7", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,128.0 A 32.0,32.0 0.0 1,0 96.0,128.0 A 32.0,32.0 0.0 1,0 32.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 144.0,200.0 A 32.0,32.0 0.0 1,0 208.0,200.0 A 32.0,32.0 0.0 1,0 144.0,200.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 144.0,56.0 A 32.0,32.0 0.0 1,0 208.0,56.0 A 32.0,32.0 0.0 1,0 144.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "ShortText" to
                    listOf(
                        PackPath("M 40.0,40.0 L 40.0,216.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 80.0,56.0 L 176.0,56.0 A 8.0,8.0 0.0 0,1 184.0,64.0 L 184.0,104.0 A 8.0,8.0 0.0 0,1 176.0,112.0 L 80.0,112.0 A 8.0,8.0 0.0 0,1 72.0,104.0 L 72.0,64.0 A 8.0,8.0 0.0 0,1 80.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 80.0,144.0 L 216.0,144.0 A 8.0,8.0 0.0 0,1 224.0,152.0 L 224.0,192.0 A 8.0,8.0 0.0 0,1 216.0,200.0 L 80.0,200.0 A 8.0,8.0 0.0 0,1 72.0,192.0 L 72.0,152.0 A 8.0,8.0 0.0 0,1 80.0,144.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "SkipNext" to
                    listOf(
                        PackPath("M 56.0,47.88 L 56.0,208.12 A 8.0,8.0 0.0 0,0 68.19,214.77 L 196.3,134.65 A 7.83,7.83 0.0 0,0 196.3,121.35000000000001 L 68.19,41.23 A 8.0,8.0 0.0 0,0 56.0,47.88", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 200.0,40.0 L 200.0,216.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "SkipPrevious" to
                    listOf(
                        PackPath("M 200.0,47.88 L 200.0,208.12 A 8.0,8.0 0.0 0,1 187.81,214.77 L 59.7,134.65 A 7.83,7.83 0.0 0,1 59.7,121.35000000000001 L 187.81,41.23 A 8.0,8.0 0.0 0,1 200.0,47.88", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 56.0,40.0 L 56.0,216.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "SmartDisplay" to
                    listOf(
                        PackPath("M 160.0,120.0 L 112.0,88.0 L 112.0,152.0 L 160.0,120.0 L 160.0,120.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 160.0,224.0 L 96.0,224.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 48.0,48.0 L 208.0,48.0 A 16.0,16.0 0.0 0,1 224.0,64.0 L 224.0,176.0 A 16.0,16.0 0.0 0,1 208.0,192.0 L 48.0,192.0 A 16.0,16.0 0.0 0,1 32.0,176.0 L 32.0,64.0 A 16.0,16.0 0.0 0,1 48.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "SmartToy" to
                    listOf(
                        PackPath("M 148.0,144.0 L 148.0,184.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 108.0,144.0 L 108.0,184.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,56.0 L 128.0,16.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 56.0,56.0 L 200.0,56.0 A 24.0,24.0 0.0 0,1 224.0,80.0 L 224.0,192.0 A 24.0,24.0 0.0 0,1 200.0,216.0 L 56.0,216.0 A 24.0,24.0 0.0 0,1 32.0,192.0 L 32.0,80.0 A 24.0,24.0 0.0 0,1 56.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 92.0,144.0 L 164.0,144.0 A 20.0,20.0 0.0 0,1 184.0,164.0 L 184.0,164.0 A 20.0,20.0 0.0 0,1 164.0,184.0 L 92.0,184.0 A 20.0,20.0 0.0 0,1 72.0,164.0 L 72.0,164.0 A 20.0,20.0 0.0 0,1 92.0,144.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Speed" to
                    listOf(
                        PackPath("M 24.0,176.0 L 24.0,153.13 C 24.0,95.65 70.15,48.2 127.63,48.0 A 104.0,104.0 0.0 0,1 232.0,152.0 L 232.0,176.0 A 8.0,8.0 0.0 0,1 224.0,184.0 L 32.0,184.0 A 8.0,8.0 0.0 0,1 24.0,176.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,48.0 L 128.0,80.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 104.0,184.0 L 168.0,96.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 200.0,136.0 L 230.78,136.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 25.39,136.0 L 56.0,136.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "SportsEsports" to
                    listOf(
                        PackPath("M 105.91,152.0 L 63.8,199.8 A 28.0,28.0 0.0 0,1 16.43,175.14000000000001 L 32.79,91.0 A 52.0,52.0 0.0 0,1 83.89,48.0 L 172.0,48.0 A 52.0,52.0 0.0 1,1 172.0,152.0 L 105.91,152.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 150.09,152.0 L 192.2,199.8 A 28.0,28.0 0.0 0,0 239.57,175.14000000000001 L 223.21,91.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 152.0,104.0 L 176.0,104.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 72.0,104.0 L 104.0,104.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 88.0,88.0 L 88.0,120.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Star" to
                    listOf(
                        PackPath("M 128.0,189.09 L 182.72,222.74 A 8.4,8.4 0.0 0,0 195.24,213.57000000000002 L 180.36,150.78000000000003 L 229.06,108.78000000000003 A 8.46,8.46 0.0 0,0 224.27,94.0 L 160.36,88.8 L 135.74,29.2 A 8.36,8.36 0.0 0,0 120.26,29.2 L 95.64,88.8 L 31.73,94.0 A 8.46,8.46 0.0 0,0 26.94,108.83 L 75.64,150.82999999999998 L 60.76,213.57 A 8.4,8.4 0.0 0,0 73.28,222.73999999999998 L 128.0,189.09", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "StarBorder" to
                    listOf(
                        PackPath("M 128.0,189.09 L 182.72,222.74 A 8.4,8.4 0.0 0,0 195.24,213.57000000000002 L 180.36,150.78000000000003 L 229.06,108.78000000000003 A 8.46,8.46 0.0 0,0 224.27,94.0 L 160.36,88.8 L 135.74,29.2 A 8.36,8.36 0.0 0,0 120.26,29.2 L 95.64,88.8 L 31.73,94.0 A 8.46,8.46 0.0 0,0 26.94,108.83 L 75.64,150.82999999999998 L 60.76,213.57 A 8.4,8.4 0.0 0,0 73.28,222.73999999999998 L 128.0,189.09", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "StayCurrentPortrait" to
                    listOf(
                        PackPath("M 164.39,145.34 A 8.0,8.0 0.0 0,1 171.98,144.65 L 219.14,165.78 A 8.0,8.0 0.0 0,1 223.94,174.08 A 48.33,48.33 0.0 0,1 176.0,216.0 A 136.0,136.0 0.0 0,1 40.0,80.0 A 48.33,48.33 0.0 0,1 81.92,32.06 A 8.0,8.0 0.0 0,1 90.22,36.86 L 111.35,84.06 A 8.0,8.0 0.0 0,1 110.69,91.59 L 89.32,117.0 A 7.93,7.93 0.0 0,0 88.77999999999999,124.81 C 97.04999999999998,141.74 114.54999999999998,159.03 131.52999999999997,167.22 A 7.92,7.92 0.0 0,0 139.35999999999999,166.63 L 164.39,145.34", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Stop" to
                    listOf(
                        PackPath("M 48.0,40.0 L 208.0,40.0 A 8.0,8.0 0.0 0,1 216.0,48.0 L 216.0,208.0 A 8.0,8.0 0.0 0,1 208.0,216.0 L 48.0,216.0 A 8.0,8.0 0.0 0,1 40.0,208.0 L 40.0,48.0 A 8.0,8.0 0.0 0,1 48.0,40.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Subscriptions" to
                    listOf(
                        PackPath("M 200.0,192.0 L 200.0,112.0 L 240.0,124.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,64.0 L 216.0,64.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,128.0 L 160.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,192.0 L 112.0,192.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 152.0,192.0 A 24.0,24.0 0.0 1,0 200.0,192.0 A 24.0,24.0 0.0 1,0 152.0,192.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Subtitles" to
                    listOf(
                        PackPath("M 112.0,155.72 A 32.0,32.0 0.0 1,1 112.0,100.28", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 192.0,155.72 A 32.0,32.0 0.0 1,1 192.0,100.28", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,56.0 L 224.0,56.0 A 8.0,8.0 0.0 0,1 232.0,64.0 L 232.0,192.0 A 8.0,8.0 0.0 0,1 224.0,200.0 L 32.0,200.0 A 8.0,8.0 0.0 0,1 24.0,192.0 L 24.0,64.0 A 8.0,8.0 0.0 0,1 32.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "SwapVert" to
                    listOf(
                        PackPath("M 112.0,176.0 L 80.0,208.0 L 48.0,176.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 144.0,80.0 L 176.0,48.0 L 208.0,80.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 80.0,48.0 L 80.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 176.0,208.0 L 176.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Swipe" to
                    listOf(
                        PackPath("M 168.0,76.0 A 20.0,20.0 0.0 0,1 208.0,76.0 L 208.0,152.0 A 80.0,80.0 0.0 0,1 128.0,232.0 C 83.82,232.0 67.25,210.72 34.68000000000001,142.0 A 20.0,20.0 0.0 0,1 69.32000000000001,122.0 L 88.0,152.0 L 88.0,60.0 A 20.0,20.0 0.0 0,1 128.0,60.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,120.0 L 128.0,44.0 A 20.0,20.0 0.0 0,1 168.0,44.0 L 168.0,120.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "SwipeVertical" to
                    listOf(
                        PackPath("M 96.0,56.0 L 128.0,24.0 L 160.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 160.0,200.0 L 128.0,232.0 L 96.0,200.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,232.0 L 128.0,24.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "SystemUpdateAlt" to
                    listOf(
                        PackPath("M 184.0,128.0 L 224.0,128.0 A 8.0,8.0 0.0 0,1 232.0,136.0 L 232.0,200.0 A 8.0,8.0 0.0 0,1 224.0,208.0 L 32.0,208.0 A 8.0,8.0 0.0 0,1 24.0,200.0 L 24.0,136.0 A 8.0,8.0 0.0 0,1 32.0,128.0 L 72.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 80.0,80.0 L 128.0,128.0 L 176.0,80.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,24.0 L 128.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Tab" to
                    listOf(
                        PackPath("M 32.0,96.0 L 224.0,96.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,48.0 L 216.0,48.0 A 8.0,8.0 0.0 0,1 224.0,56.0 L 224.0,200.0 A 8.0,8.0 0.0 0,1 216.0,208.0 L 40.0,208.0 A 8.0,8.0 0.0 0,1 32.0,200.0 L 32.0,56.0 A 8.0,8.0 0.0 0,1 40.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "TextFields" to
                    listOf(
                        PackPath("M 232.0,192.0 L 232.0,132.0 C 232.0,116.53999999999999 217.67,104.0 200.0,104.0 C 190.44,104.0 181.86,106.18 176.0,112.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 144.0,192.0 L 80.0,56.0 L 16.0,192.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 125.18,152.0 L 34.82,152.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 168.0,164.0 A 32.0,28.0 0.0 1,0 232.0,164.0 A 32.0,28.0 0.0 1,0 168.0,164.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "ThumbDown" to
                    listOf(
                        PackPath("M 32.0,48.0 L 80.0,48.0 L 80.0,48.0 L 80.0,152.0 L 80.0,152.0 L 32.0,152.0 A 8.0,8.0 0.0 0,1 24.0,144.0 L 24.0,56.0 A 8.0,8.0 0.0 0,1 32.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 80.0,152.0 L 120.0,232.0 A 32.0,32.0 0.0 0,0 152.0,200.0 L 152.0,176.0 L 216.0,176.0 A 16.0,16.0 0.0 0,0 231.87,158.0 L 219.87,62.0 A 16.0,16.0 0.0 0,0 204.0,48.0 L 80.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "ThumbUp" to
                    listOf(
                        PackPath("M 32.0,104.0 L 80.0,104.0 L 80.0,104.0 L 80.0,208.0 L 80.0,208.0 L 32.0,208.0 A 8.0,8.0 0.0 0,1 24.0,200.0 L 24.0,112.0 A 8.0,8.0 0.0 0,1 32.0,104.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 80.0,104.0 L 120.0,24.0 A 32.0,32.0 0.0 0,1 152.0,56.0 L 152.0,80.0 L 216.0,80.0 A 16.0,16.0 0.0 0,1 231.87,98.0 L 219.87,194.0 A 16.0,16.0 0.0 0,1 204.0,208.0 L 80.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Timer" to
                    listOf(
                        PackPath("M 128.0,136.0 L 168.0,96.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 104.0,16.0 L 152.0,16.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,136.0 A 88.0,88.0 0.0 1,0 216.0,136.0 A 88.0,88.0 0.0 1,0 40.0,136.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Upload" to
                    listOf(
                        PackPath("M 176.0,128.0 L 224.0,128.0 A 8.0,8.0 0.0 0,1 232.0,136.0 L 232.0,200.0 A 8.0,8.0 0.0 0,1 224.0,208.0 L 32.0,208.0 A 8.0,8.0 0.0 0,1 24.0,200.0 L 24.0,136.0 A 8.0,8.0 0.0 0,1 32.0,128.0 L 80.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 80.0,72.0 L 128.0,24.0 L 176.0,72.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,128.0 L 128.0,24.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "VerticalAlignBottom" to
                    listOf(
                        PackPath("M 216.0,216.0 L 40.0,216.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 124.0,100.0 L 220.0,100.0 A 8.0,8.0 0.0 0,1 228.0,108.0 L 228.0,148.0 A 8.0,8.0 0.0 0,1 220.0,156.0 L 124.0,156.0 A 8.0,8.0 0.0 0,1 116.0,148.0 L 116.0,108.0 A 8.0,8.0 0.0 0,1 124.0,100.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 64.0,32.0 L 104.0,32.0 A 8.0,8.0 0.0 0,1 112.0,40.0 L 112.0,176.0 A 8.0,8.0 0.0 0,1 104.0,184.0 L 64.0,184.0 A 8.0,8.0 0.0 0,1 56.0,176.0 L 56.0,40.0 A 8.0,8.0 0.0 0,1 64.0,32.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "VideoCall" to
                    listOf(
                        PackPath("M 160.0,112.0 L 112.0,80.0 L 112.0,144.0 L 160.0,112.0 L 160.0,112.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,208.0 L 224.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,48.0 L 216.0,48.0 A 8.0,8.0 0.0 0,1 224.0,56.0 L 224.0,168.0 A 8.0,8.0 0.0 0,1 216.0,176.0 L 40.0,176.0 A 8.0,8.0 0.0 0,1 32.0,168.0 L 32.0,56.0 A 8.0,8.0 0.0 0,1 40.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "VideoLibrary" to
                    listOf(
                        PackPath("M 128.0,48.0 L 128.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,80.0 L 224.0,80.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,176.0 L 224.0,176.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 80.0,48.0 L 80.0,80.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 176.0,48.0 L 176.0,80.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 80.0,176.0 L 80.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 176.0,176.0 L 176.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,48.0 L 216.0,48.0 A 8.0,8.0 0.0 0,1 224.0,56.0 L 224.0,200.0 A 8.0,8.0 0.0 0,1 216.0,208.0 L 40.0,208.0 A 8.0,8.0 0.0 0,1 32.0,200.0 L 32.0,56.0 A 8.0,8.0 0.0 0,1 40.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "Visibility" to
                    listOf(
                        PackPath("M 128.0,56.0 C 48.0,56.0 16.0,128.0 16.0,128.0 C 16.0,128.0 48.0,200.0 128.0,200.0 C 208.0,200.0 240.0,128.0 240.0,128.0 C 240.0,128.0 208.0,56.0 128.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 88.0,128.0 A 40.0,40.0 0.0 1,0 168.0,128.0 A 40.0,40.0 0.0 1,0 88.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "VisibilityOff" to
                    listOf(
                        PackPath("M 32.0,104.0 C 48.81,124.81 79.63,152.0 128.0,152.0 C 176.37,152.0 207.19,124.81 224.0,104.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 224.0,168.0 L 200.62,127.09", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 160.0,192.0 L 152.91,149.45", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 96.0,192.0 L 103.09,149.45", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,168.0 L 55.38,127.09", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "VolumeDown" to
                    listOf(
                        PackPath("M 80.0,168.0 L 32.0,168.0 A 8.0,8.0 0.0 0,1 24.0,160.0 L 24.0,96.0 A 8.0,8.0 0.0 0,1 32.0,88.0 L 80.0,88.0 L 152.0,32.0 L 152.0,224.0 L 80.0,168.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 192.0,106.85 A 32.0,32.0 0.0 0,1 192.0,149.14999999999998", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 80.0,88.0 L 80.0,168.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "VolumeUp" to
                    listOf(
                        PackPath("M 80.0,168.0 L 32.0,168.0 A 8.0,8.0 0.0 0,1 24.0,160.0 L 24.0,96.0 A 8.0,8.0 0.0 0,1 32.0,88.0 L 80.0,88.0 L 152.0,32.0 L 152.0,224.0 L 80.0,168.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 192.0,106.85 A 32.0,32.0 0.0 0,1 192.0,149.14999999999998", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 221.67,80.0 A 72.0,72.0 0.0 0,1 221.67,176.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 80.0,88.0 L 80.0,168.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "WebStories" to
                    listOf(
                        PackPath("M 32.0,200.0 A 16.0,16.0 0.0 0,0 48.0,184.0 L 48.0,64.0 A 8.0,8.0 0.0 0,1 56.0,56.0 L 216.0,56.0 A 8.0,8.0 0.0 0,1 224.0,64.0 L 224.0,184.0 A 16.0,16.0 0.0 0,1 208.0,200.0 L 32.0,200.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 32.0,200.0 A 16.0,16.0 0.0 0,1 16.0,184.0 L 16.0,88.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 96.0,112.0 L 176.0,112.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 96.0,144.0 L 176.0,144.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "download" to
                    listOf(
                        PackPath("M 184.0,128.0 L 224.0,128.0 A 8.0,8.0 0.0 0,1 232.0,136.0 L 232.0,200.0 A 8.0,8.0 0.0 0,1 224.0,208.0 L 32.0,208.0 A 8.0,8.0 0.0 0,1 24.0,200.0 L 24.0,136.0 A 8.0,8.0 0.0 0,1 32.0,128.0 L 72.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 80.0,80.0 L 128.0,128.0 L 176.0,80.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,24.0 L 128.0,128.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "dual_screen" to
                    listOf(
                        PackPath("M 160.0,176.0 L 40.0,176.0 A 16.0,16.0 0.0 0,1 24.0,160.0 L 24.0,64.0 A 16.0,16.0 0.0 0,1 40.0,48.0 L 184.0,48.0 A 16.0,16.0 0.0 0,1 200.0,64.0 L 200.0,80.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,208.0 L 88.0,208.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 192.0,112.0 L 208.0,112.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 152.0,104.0 L 248.0,104.0 A 16.0,16.0 0.0 0,1 264.0,120.0 L 264.0,168.0 A 16.0,16.0 0.0 0,1 248.0,184.0 L 152.0,184.0 A 16.0,16.0 0.0 0,1 136.0,168.0 L 136.0,120.0 A 16.0,16.0 0.0 0,1 152.0,104.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "splitscreen_bottom" to
                    listOf(
                        PackPath("M 96.0,56.0 L 128.0,24.0 L 160.0,56.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 160.0,200.0 L 128.0,232.0 L 96.0,200.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 48.0,152.0 L 208.0,152.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 48.0,104.0 L 208.0,104.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,104.0 L 128.0,24.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,232.0 L 128.0,152.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "touch_double" to
                    listOf(
                        PackPath("M 168.0,76.0 A 20.0,20.0 0.0 0,1 208.0,76.0 L 208.0,152.0 A 80.0,80.0 0.0 0,1 128.0,232.0 C 83.82,232.0 67.25,210.72 34.68000000000001,142.0 A 20.0,20.0 0.0 0,1 69.32000000000001,122.0 L 88.0,152.0 L 88.0,60.0 A 20.0,20.0 0.0 0,1 128.0,60.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,120.0 L 128.0,44.0 A 20.0,20.0 0.0 0,1 168.0,44.0 L 168.0,120.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "touch_long" to
                    listOf(
                        PackPath("M 168.0,76.0 A 20.0,20.0 0.0 0,1 208.0,76.0 L 208.0,152.0 A 80.0,80.0 0.0 0,1 128.0,232.0 C 83.82,232.0 67.25,210.72 34.68000000000001,142.0 A 20.0,20.0 0.0 0,1 69.32000000000001,122.0 L 88.0,152.0 L 88.0,60.0 A 20.0,20.0 0.0 0,1 128.0,60.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 128.0,120.0 L 128.0,44.0 A 20.0,20.0 0.0 0,1 168.0,44.0 L 168.0,120.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
                "video_template" to
                    listOf(
                        PackPath("M 32.0,96.0 L 224.0,96.0", fill = false, stroke = true, strokeWidth = 16f),
                        PackPath("M 40.0,48.0 L 216.0,48.0 A 8.0,8.0 0.0 0,1 224.0,56.0 L 224.0,200.0 A 8.0,8.0 0.0 0,1 216.0,208.0 L 40.0,208.0 A 8.0,8.0 0.0 0,1 32.0,200.0 L 32.0,56.0 A 8.0,8.0 0.0 0,1 40.0,48.0", fill = false, stroke = true, strokeWidth = 16f),
                    ),
            ),
    )

