<?php
/**
 * Created by PhpStorm.
 * User: Shamik
 * Date: 13-08-2016
 * Time: 2:50
 */

/*
define( TIMEBEFORE_NOW,         'now' );
define( TIMEBEFORE_MINUTE,      '{num} minute ago' );
define( TIMEBEFORE_MINUTES,     '{num} minutes ago' );
define( TIMEBEFORE_HOUR,        '{num} hour ago' );
define( TIMEBEFORE_HOURS,       '{num} hours ago' );
define( TIMEBEFORE_YESTERDAY,   'yesterday' );
define( TIMEBEFORE_FORMAT,      '%e %b' );
define( TIMEBEFORE_FORMAT_YEAR, '%e %b, %Y' );
*/


/* TODO Remember to test this */
function getTimeAgo($time)
{ 
    $out    = ''; // what we will print out
    $now    = time(); // current time
    $time = strtotime($time);
    $diff   = $now - $time; // difference between the current and the provided dates
    $timeBeforeNow = "now";
    $timeBeforeMinute = "{num} min ago";
    $timeBeforeMinutes = "{num} mins ago";
    $timeBeforeHour = "{num} hr ago";
    $timeBeforeHours = "{num} hrs ago";
    $timeBeforeYesterday = "yesterday";
    $timeBeforeFormat = "%e %b";
    $timeBeforeFormatYear = "%e %b, %Y";

    if( $diff < 60 ) // it happened now
        return $timeBeforeNow;

    elseif( $diff < 3600 ) // it happened X minutes ago
        return str_replace( '{num}', ( $out = round( $diff / 60 ) ), $out == 1 ? $timeBeforeMinute : $timeBeforeMinutes );

    elseif( $diff < 3600 * 24 ) // it happened X hours ago
        return str_replace( '{num}', ( $out = round( $diff / 3600 ) ), $out == 1 ? $timeBeforeHour : $timeBeforeHours );

    elseif( $diff < 3600 * 24 * 2 ) // it happened yesterday
        return $timeBeforeYesterday;

    else // falling back on a usual date format as it happened later than yesterday
        return strftime( date( 'Y', $time ) == date( 'Y' ) ? $timeBeforeFormat : $timeBeforeFormatYear, $time );
}

function getInTime($time)
{
    $out    = ''; // what we will print out
    $time = strtotime($time);
    $now    = time(); // current time
    $diff   = $time - $now; // difference between the current and the provided dates
    $timeBeforeNow = "now";
    $timeBeforeMinute = "in {num} min";
    $timeBeforeMinutes = "in {num} mins";
    $timeBeforeHour = "in {num} hr";
    $timeBeforeHours = "in {num} hrs";
    $timeBeforeYesterday = "tomorrow";
    $timeBeforeFormat = "%e %b";
    $timeBeforeFormatYear = "%e %b, %Y";

    if( $diff < 60 ) // it happened now
        return $timeBeforeNow;

    elseif( $diff < 3600 ) // it happened X minutes ago
        return str_replace( '{num}', ( $out = round( $diff / 60 ) ), $out == 1 ? $timeBeforeMinute : $timeBeforeMinutes );

    elseif( $diff < 3600 * 24 ) // it happened X hours ago
        return str_replace( '{num}', ( $out = round( $diff / 3600 ) ), $out == 1 ? $timeBeforeHour : $timeBeforeHours );

    elseif( $diff < 3600 * 24 * 2 ) // it happened yesterday
        return $timeBeforeYesterday;

    else // falling back on a usual date format as it happened later than yesterday
        return strftime( date( 'Y', $time ) == date( 'Y' ) ? $timeBeforeFormat : $timeBeforeFormatYear, $time );
}


function getServerTimeComplete(){
    date_default_timezone_set("Asia/Kolkata");
    $now = DateTime::createFromFormat('U.u', number_format(microtime(true), 6, '.', ''));
    $local = $now->setTimeZone(new DateTimeZone('Asia/Kolkata'));
    $serverTimeComplete = $local->format('Y-m-d H:i:s.u');
    return $serverTimeComplete;
}


function getDayNumber(){
    date_default_timezone_set("Asia/Kolkata");
    $dayNumber = date("z") + 1;
    return $dayNumber;
}

function getWeekNumber(){
    $weekNumber = date("W");
    return $weekNumber;
}
function getYear(){
    date_default_timezone_set("Asia/Kolkata");
    $year = date("Y");
    return $year;
}

function getMonth(){
    date_default_timezone_set("Asia/Kolkata");
    $month = date("m");
    return $month;
}

function getDayDate(){
    date_default_timezone_set("Asia/Kolkata");
    $dayDate = date("d");
    return $dayDate;
}

function getHour(){
    date_default_timezone_set("Asia/Kolkata");
    $hour = date("H");
    return $hour;
}

function getMinute(){
    date_default_timezone_set("Asia/Kolkata");
    $hour = date("i");
    return $hour;
}

function getTodayDate(){
    date_default_timezone_set("Asia/Kolkata");
    $hour = date("Y-m-d");
    return $hour;
}

function getSimpleTime(){
    date_default_timezone_set("Asia/Kolkata");
    $hour = date("H:i:s");
    return $hour;
}

function getComplexTime(){
    date_default_timezone_set("Asia/Kolkata");
    $now = DateTime::createFromFormat('U.u', number_format(microtime(true), 6, '.', ''));
    $local = $now->setTimeZone(new DateTimeZone('Asia/Kolkata'));
    $complexTime = $local->format("H:i:s.u");
    return $complexTime;
}

function getDay(){
    date_default_timezone_set("Asia/Kolkata");
    $day = date("l");
    return $day;
}

function getOrdinalSuffix($number) {
    $ends = array('th','st','nd','rd','th','th','th','th','th','th');
    if ((($number % 100) >= 11) && (($number%100) <= 13))
        return $number. 'th';
    else
        return $number. $ends[$number % 10];
}
