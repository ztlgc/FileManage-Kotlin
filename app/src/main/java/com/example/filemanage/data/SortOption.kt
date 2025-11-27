package com.example.filemanage.data

/**
 * 排序选项
 */
enum class SortOption(val displayName: String) {
    NAME_ASC("按名称升序"),
    NAME_DESC("按名称降序"),
    SIZE_ASC("按大小升序"),
    SIZE_DESC("按大小降序"),
    DATE_ASC("按时间升序"),
    DATE_DESC("按时间降序")
}

/**
 * 筛选类型
 */
enum class FilterType {
    ALL,        // 全部文件
    GREATER,    // 大于指定大小
    LESS        // 小于指定大小
}

/**
 * 文件大小筛选选项
 */
data class SizeFilter(
    val type: FilterType = FilterType.ALL,
    val size: Long = 0,
    val displayName: String = "全部文件"
) {
    companion object {
        val ALL = SizeFilter(FilterType.ALL, 0, "全部文件")
        
        /**
         * 创建"大于"筛选
         * @param size 大小（字节）
         * @param sizeText 显示文本，如 "100 MB"
         */
        fun greaterThan(size: Long, sizeText: String): SizeFilter {
            return SizeFilter(FilterType.GREATER, size, "大于 $sizeText")
        }
        
        /**
         * 创建"小于"筛选
         * @param size 大小（字节）
         * @param sizeText 显示文本，如 "100 MB"
         */
        fun lessThan(size: Long, sizeText: String): SizeFilter {
            return SizeFilter(FilterType.LESS, size, "小于 $sizeText")
        }
    }
    
    /**
     * 判断文件是否符合筛选条件
     */
    fun matches(fileSize: Long): Boolean {
        return when (type) {
            FilterType.ALL -> true
            FilterType.GREATER -> fileSize > size
            FilterType.LESS -> fileSize < size
        }
    }
}
