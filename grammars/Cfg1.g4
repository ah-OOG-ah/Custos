grammar Cfg1;

// A comment is discarded.
COMMENT : '#' .*? '\n' -> skip ;

fragment DIGIT : [0-9] ;
fragment CHAR : [a-zA-Z\u0080-\u00FF_] ;
// Identifiers start with a letter
ID : CHAR (CHAR|DIGIT)* ;

// Integers can be negated
//INTEGER : '-'?DIGIT+ ;

// Escaped strings are uoted
ESTR : '"' ('\\'|'\\"'|.)*? '"' ;

// Values start with a '='
BOOL : '=' ('true'|'false') ;
INT : '=' '-'? DIGIT+ ;
// Strings may not start with {, as that is ambiguous with string lists.
STR : '=' (~[{\n]~[\n]*)?|ESTR;

// Finally: string lists. aaaaa
fragment RAW_STR : ~[ \t\r\n},]+ ;
fragment WS : [ \r\t\n]+;
STRLS : '={' (WS? (RAW_STR|ESTR) (WS? ',' WS? (RAW_STR|ESTR))* )? WS? '}' ;

// Discard further whitespace
FWS : [ \r\t\n]+ -> skip ;

// A config file is made of pieces
file : piece* EOF;

// A piece is a config or group, preceded by comments.
piece : (cfg|group) ;

// A config is a boolean, int, string, or string list
cfg : boolCfg|intCfg|strCfg|strListCfg;
// A group is a string, wrapping pieces in brackets
group : (ESTR|ID) '{' piece* '}' ;

// A boolean config is
boolCfg : 'B:' ID BOOL ;
intCfg : 'I:' ID INT ;
// The lexer can't distinguish these two, just accept either.
strCfg : 'S:' ID (STR|INT) ;
strListCfg : 'S:' ID STRLS ;