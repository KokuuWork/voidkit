package org.voidkit.essentials

import java.util.UUID

/** /tpa 请求接受后的移动方向。 */
data class TpaPlan(val mover: UUID, val anchor: UUID)

object TpaPlans {
    /** from 是请求发起者，to 是收到请求的人。 */
    fun afterAccept(from: UUID, to: UUID, here: Boolean): TpaPlan =
        if (here) TpaPlan(mover = to, anchor = from)
        else TpaPlan(mover = from, anchor = to)
}
