package app.aaps.plugins.sync.nsclientV3.extensions

import app.aaps.core.data.model.CA
import app.aaps.core.data.model.IDs
import app.aaps.core.data.pump.defs.PumpType
import app.aaps.core.data.time.T
import app.aaps.core.interfaces.utils.HardLimits
import app.aaps.core.nssdk.localmodel.treatment.EventType
import app.aaps.core.nssdk.localmodel.treatment.NSCarbs
import kotlin.math.min

fun NSCarbs.toCarbs(): CA =
    CA(
        isValid = isValid,
        timestamp = date ?: throw IllegalArgumentException(),
        utcOffset = T.mins(utcOffset ?: 0L).msecs(),
        amount = min(carbs, HardLimits.MAX_CARBS.toDouble()),
        notes = notes,
        duration = min(duration ?: 0L, T.hours(HardLimits.MAX_CARBS_DURATION_HOURS).msecs()),
        ids = IDs(nightscoutId = identifier, pumpId = pumpId, pumpType = PumpType.fromString(pumpType), pumpSerial = pumpSerial, endId = endId)
    )

/**
 * Value of the `device` field for carbs sent to Nightscout.
 *
 * Nightscout makes the `identifier` of a new treatment from `device`, `date` and `eventType`.
 * A bolus and its carbs from the bolus wizard have the same `date` and the same `eventType`
 * ("Meal Bolus"). The bolus has no `device`. Without this value the carbs get the same
 * `identifier` as the bolus. Nightscout then sees the carbs as a duplicate of the bolus and
 * replaces the bolus, so the insulin is lost.
 */
const val NS_CARBS_DEVICE = "AAPS carbs"

fun CA.toNSCarbs(): NSCarbs =
    NSCarbs(
        device = NS_CARBS_DEVICE,
        eventType = if (amount < 12) EventType.CARBS_CORRECTION else EventType.MEAL_BOLUS,
        isValid = isValid,
        date = timestamp,
        utcOffset = T.msecs(utcOffset).mins(),
        carbs = amount,
        notes = notes,
        duration = if (duration != 0L) duration else null,
        identifier = ids.nightscoutId,
        pumpId = ids.pumpId,
        pumpType = ids.pumpType?.name,
        pumpSerial = ids.pumpSerial,
        endId = ids.endId
    )
