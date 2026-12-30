grammar SUTxt;

HEADER : '\n[' [a-z]* ']' ;
KEY : [a-z_.]+ ;
VALUE : ':' ~[\n]* ;

// Comments start with //, and may extend across multiple lines
fragment WS_NO_NL : [ \t]+ ;
COMMENT : (WS_NO_NL? '//' .*? '\n')+ ;

// Discard whitespace
WS : [ \r\t\n]+ -> skip ;

// A file is made of groups.
file : group* EOF ;

// A group is a header, followed by properties, possibly preceded by comments
group: COMMENT* HEADER property*;
property: COMMENT* KEY VALUE;
