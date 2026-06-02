package rishat.subservice.exception

import rishat.subservice.Status

class IllegalStatusTransitionException(val id: Long, val from: Status, val to: Status, val reason: String) :
    RuntimeException("tried to change status on id: $id from $from to $to, but couldn't: $reason")