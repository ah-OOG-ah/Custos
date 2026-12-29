grammar ForgeCfg;
@parser::members {
public boolean isMutator = false;
}

// A comment is potentially multiple lines
fragment WS_NO_NL : [ \t]+ ;
COMMENT : ('#' .*? '\n' WS_NO_NL?)+ ;

// Escaped strings are uoted
ESTR : '"' ('\\'|'\\"'|.)*? '"' ;

fragment DIGIT : [0-9] ;
fragment CHAR : [a-zA-Z\u0080-\u00FF_] ;
// Raw identifiers start with a letter, or are ESTRs
ID : CHAR (CHAR|DIGIT)* ;

// Values start with a '='
BOOL : '=' ('true'|'false') ;
INT : '=' '-'? DIGIT+ ;
// Strings may not start with {, as that is ambiguous with string lists.
STR : '=' (~[{\n]~[\n]*)?|ESTR;

// Finally: string lists. aaaaa
fragment RAW_STR : ~[ \t\r\n},]+ ;
fragment WS : [ \r\t\n]+;
STRLS : '=' WS? '{' (WS? (RAW_STR|ESTR) (WS? ',' WS? (RAW_STR|ESTR))* )? WS? '}' ;

// Discard further whitespace
FWS : [ \r\t\n]+ -> skip ;

// A config file is made of pieces
file : piece* EOF;

// A piece is a config or group, preceded by comments.
piece : comments? (cfg|group) ;

// This is only separate so it parses in the right order
comments : COMMENT+ ;
// A config is a boolean, int, string, or string list
cfg : boolCfg|intCfg|strCfg|strListCfg;
// A group is a string, wrapping pieces in brackets
group : id groupContent ;
// Split so we exit the group ID before entering the group's content.
// There's gotta be a better way to do this...
groupContent : '{' piece* '}' ;

id : ID|ESTR ;

boolCfg : 'B:' id BOOL ;
intCfg : 'I:' id INT ;
// The lexer can't distinguish these two, just accept either.
strCfg : 'S:' id (STR|INT) ;

// String list configs take a mutator - replace, append, subtract - iff we're parsing a mutation file.
strListCfg : {isMutator}?  mutator 'S:' id STRLS
           | {!isMutator}? 'S:' id STRLS ;
mutator : '=' | '+' | '-' ;