package org.vib.toolbox.reader

import java.io.Reader

fun IHistoryReader.readToLineBreak(matchPosition: MatchPosition = MatchPosition.AFTER, trimmed: Boolean = true, readLimit: IHistoryReader.ReadLimit = IHistoryReader.ReadLimit.UNLIMITED): String? {
    if(matchPosition == MatchPosition.AFTER && trimmed){
        if(!hasNext()) return null
        val res =  readTo('\n', '\r', matchPosition = MatchPosition.BEFORE, readLimit = readLimit, nullIfNotFound = false)
        if(peekNext() == '\r') {
            goForward()
        }
        if(peekNext() == '\n'){
            goForward()
        }
        return res
    }
    else {
        return readTo('\n', '\r', matchPosition = matchPosition, readLimit = readLimit, nullIfNotFound = true)
    }
}

fun HistoryReader.skipSpaces(readFirstAfterSpace: Boolean = false) : Int{
    val space = ' '

    val currentIsSpace = peekCurrent() == space
    var cnt = 0
    var spaceDetected = false;
    var next : Char?
    while (true){
        next = readChar() ?: return cnt

        if(next == space){
            cnt++
            spaceDetected = true
        }
        else{
            if(cnt == 0){
                if(!currentIsSpace) {
                    goBack()
                }
                else if(!readFirstAfterSpace){
                    goBack()
                }
            }
            if(cnt > 0 && !readFirstAfterSpace) {
                goBack()
            }
            break
        }
    }

    return cnt
}

/**
 * @param goToPreviousLine - if current position is begin of a line (\n) -> go to previous line
 */
fun IHistoryReader.goBackToLineBegin(goToPreviousLine: Boolean = false): Boolean {
    if((peekCurrent() == '\n') && !goToPreviousLine ) return true
   val res = goBackTo('\n', matchPosition = MatchPosition.AFTER)
   return res || markPosition() == 0L // 0 -> start of a stream
}


/**
 * Reads and returns the text located between the given start and end markers.
 *
 * The reader position is moved to the first occurrence of the {@code start} marker,
 * and the content up to the {@code end} marker is returned. The returned text
 * does not include either marker.
 *
 * If the {@code end} marker cannot be found within the specified {@code readLimit},
 * this method returns {@code null}.
 *
 * After a successful read:
 * - When {@code matchPosition == MatchPosition.AFTER}, the reader position is moved
 *   to immediately after the {@code end} marker.
 * - Otherwise, the reader position remains before the {@code end} marker.
 *
 * @param start marker indicating where the content begins.
 * @param end marker indicating where the content ends.
 * @param matchPosition determines the final reader position relative to the
 *                      {@code end} marker after a successful read.
 * @param readLimit maximum amount of content that may be scanned while searching
 *                  for the {@code end} marker.
 * @return the text between {@code start} and {@code end}, or {@code null}
 *         if the {@code end} marker cannot be found.
 */
fun IHistoryReader.readBetween(start: String, end: String, matchPosition: MatchPosition = MatchPosition.AFTER, readLimit: IHistoryReader.ReadLimit = IHistoryReader.ReadLimit.UNLIMITED): String? {
    if(!goForwardTo(start, matchPosition = MatchPosition.AFTER)) return null
    val text = readTo(end, matchPosition = MatchPosition.BEFORE, readLimit = readLimit, nullIfNotFound = true) ?: return null
    if(matchPosition == MatchPosition.AFTER) {
        goForward(end.length)
    }
    return text
}



/**
 * Reads and returns the text located between the given start and end markers.
 *
 * The reader position is moved to the first occurrence of the {@code start} marker,
 * and the content up to the {@code end} marker is returned. The returned text
 * does not include either marker.
 *
 * If the {@code end} marker cannot be found within the specified {@code readLimit},
 * this method returns {@code null}.
 *
 * After a successful read:
 * - When {@code matchPosition == MatchPosition.AFTER}, the reader position is moved
 *   to immediately after the {@code end} marker.
 * - Otherwise, the reader position remains before the {@code end} marker.
 *
 * @param start marker indicating where the content begins.
 * @param end marker indicating where the content ends.
 * @param matchPosition determines the final reader position relative to the
 *                      {@code end} marker after a successful read.
 * @param readLimit maximum amount of content that may be scanned while searching
 *                  for the {@code end} marker.
 * @return the text between {@code start} and {@code end}, or {@code null}
 *         if the {@code end} marker cannot be found.
 */
fun IHistoryReader.readBetween(start: Char, end: Char, matchPosition: MatchPosition = MatchPosition.AFTER, readLimit: IHistoryReader.ReadLimit = IHistoryReader.ReadLimit.UNLIMITED): String? {
    return readBetween(start.toString(), end.toString(), matchPosition, readLimit)
}

fun IHistoryReader.readRemaining(): String {
    if (this is Reader) {
        return readText()
    }

    val sb = StringBuilder()
    val eofMarker = 0x00.toChar()

    while (hasNext()) {
        val text = readTo(
            eofMarker,
            matchPosition = MatchPosition.BEFORE,
            nullIfNotFound = false
        ) ?: break

        sb.append(text)
    }

    return sb.toString()
}