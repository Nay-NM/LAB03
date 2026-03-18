package cr.ac.una.lab03.presentation.navigation

object Routes {
    const val LIST = "list"

    const val DETAIL = "detail/{id}"

    const val EDIT = "edit?id={id}"

    const val BUDGET_EDIT = "budget_edit"

    fun detail(id: Long) = "detail/$id"

    fun edit(id: Long?) =
        if (id == null) "edit" else "edit?id=$id"
}