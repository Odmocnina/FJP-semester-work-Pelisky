grammar CustomLang;

// ==========================================
// PARSER (Syntactic rules)
// ==========================================


// this says where is the code file
@header {
    package cz.zcu;
}

// ============================= program definition ======================
// this is the name of the code at the top of the file, const procedure and functions block are not mandatory, code is
program
    : PROGRAM ID SEMI constBlock? procBlock? funcBlock? codeBlock EOF
    ;

// ==================================================================
// ========================== Blocks =================================
// block for constants multiple constants or not any, LBRACE and RBRACE are {}
constBlock
    : CONST LBRACE constDecl* RBRACE
    ;

constDecl
    : type ID ASSIGN expr SEMI
    ;

procBlock
    : PROCEDURES LBRACE procDecl* RBRACE
    ;

// LPAREN and RPAREN are the ()
procDecl
    : ID LPAREN paramList? RPAREN block
    ;

funcBlock
    : FUNCTIONS LBRACE funcDecl* RBRACE
    ;

funcDecl
    : ID LPAREN paramList? RPAREN COLON type block
    ;

codeBlock
    : CODE block
    ;

block
    : LBRACE statement* RBRACE
    ;

// ========================================================================
// ================================ Parameters ============================

paramList
    : param (COMMA param)*
    ;

param
    : ID COLON type
    ;

// ========================================================================
// ============================== Commands ================================

statement
    : varDecl		# declStatement		// assigment and declaration of new
    | idStat		# idStatement		// assigment of existing and calling of function
    | forStat		#forStatement		// for cycle
    | whileStat		#whileStatement		// while cycle
    | doWhileStat	#doWhileStatement	// do while cycle
    | repeatStat	#repeatStatement	// repeat cycle
    | untilRepeatStat	#untilRepeatStatement	// until repeat cycle
    | ifStat		#ifStatement		// if condition
    | returnStat	#returnStatement	// return from fnc
    ;

varDecl
    : VAR type ID ( (ASSIGN) expr )? SEMI
    ;

// ============ this is so that there isn't a collision in callStat =====================
idStat
    : ID ( assignTail | callTail )
    ;

assignTail
    : arrayExprTail? ASSIGN expr SEMI
    ;

callTail
    : LPAREN argList? RPAREN SEMI
    ;

// ==============================================================================

// cycles

forStat
    : FOR LPAREN ID COLON expr ARROW expr RPAREN DO block
    ;

whileStat
    : WHILE LPAREN expr RPAREN DO block
    ;

doWhileStat
    : DO block WHILE LPAREN expr RPAREN SEMI
    ;

repeatStat
    : REPEAT block UNTIL LPAREN expr RPAREN SEMI
    ;

untilRepeatStat
    : UNTIL LPAREN expr RPAREN REPEAT block
    ;

// ---------------

ifStat
    : IF LPAREN expr RPAREN THEN block (ELSE block)?
    ;

returnStat
    : RETURN expr SEMI
    ;

argList
    : expr (COMMA expr)*
    ;

type
    : INT_TYPE | BOOL_TYPE | REAL_TYPE
    | ARRAY_TYPE | STRING_TYPE
    ;

// expressions
expr
    : prefixOp LPAREN argList RPAREN            #prefixExpr			// Binary op +(2, 2) or <(a, b)
    | QUESTION LPAREN condition=expr COMMA
                         trueExpr=expr  COMMA
                         falseExpr=expr RPAREN  #ternaryExpr      // ?(condition, ifTrue, ifFalse)
    | ID ( callExprTail | arrayExprTail )  		#callExpr			// call of function or a variable: myFunc(1, 2), its united so that it doesnt do collisions
    | MINUS  minusFollow						#minusFollowExpr	// either unary minus or a minus expression
    | INT_LITERAL								#intLitExpr			// numbers, text, booleans
    | REAL_LITERAL								#realLitExpr
    | STRING_LITERAL 							#strLitExpr
    | BOOL_LITERAL 								#boolLitExpr
    | LBRACKET argList? RBRACKET				#arrayLitExpr		// array literal ([] that can have values inside)
    ;

callExprTail
	: ( LPAREN argList? RPAREN )? ;

arrayExprTail
	: LBRACKET expr RBRACKET;

minusFollow
    : expr                                		#unaryMinusExpr
    | LPAREN argList RPAREN						#minusExpr
    ;

prefixOp
    : PLUS | MUL | DIV | MOD | compareOp | CONCAT
    ;

compareOp
    : LESS | GREATER | LESS_EQ | GREATER_EQ | NEQ_OP | EQUAL | AND | OR | NEGATION
    ;

// ==========================================
// LEXER (lexical rules), keywords
// ==========================================

PROGRAM    : 'Program' ;
CONST      : 'Const' ;
PROCEDURES : 'Procedures' ;
FUNCTIONS  : 'Functions' ;
CODE       : 'Code' ;
VAR        : 'var' ;
RETURN     : 'return' ;
FOR        : 'for' ;
TO         : 'to' ;
DO         : 'do' ;
WHILE      : 'while' ;
REPEAT     : 'repeat' ;
UNTIL      : 'until' ;
IF         : 'if' ;
THEN       : 'then' ;
ELSE       : 'else' ;
ARROW      : '->' ;

// Data types
INT_TYPE   : 'int';
BOOL_TYPE  : 'bool';
REAL_TYPE  : 'real';
STRING_TYPE: 'str';
fragment TYPE       : INT_TYPE | BOOL_TYPE | REAL_TYPE ;
ARRAY_TYPE : 'array-' TYPE '-' [1-9] [0-9]* ;

// values of the types
BOOL_LITERAL   : 'true' | 'false' ;
INT_LITERAL    : [0-9]+ ;
REAL_LITERAL   : [0-9]+ '.' [0-9]+ ;
STRING_LITERAL : '"' ~["]* '"' ; 


// arithmetic operators
PLUS       : '+' ;
MINUS      : '-' ;
MUL        : '*' ;
DIV        : '/' ;
MOD        : '%' ;

// comparison operators
EQUAL      : '=' ;
LESS       : '<' ;
GREATER    : '>' ;
LESS_EQ    : '<=' ;
GREATER_EQ : '>=' ;
NEQ_OP     : '!=' ;

// logical operators
AND        : '&' ;
OR         : '|' ;
NEGATION   : '!' ;

// ternary operator
QUESTION   : '?' ;

// rest
ASSIGN     : ':=' ;
CONCAT	   : '.' ;

// wrapping and ending of the commands
LPAREN : '(' ;
RPAREN : ')' ;
LBRACE : '{' ;
RBRACE : '}' ;
LBRACKET : '[' ;
RBRACKET : ']' ;
SEMI   : ';' ;
COLON  : ':' ;
COMMA  : ',' ;

// Identifiers, names of variables/functions...
ID : [a-zA-Z_][a-zA-Z0-9_]* ;

// ignoring of the whitespace and comments
WS            : [ \t\r\n]+ -> skip ;
LINE_COMMENT  : '//' ~[\r\n]* -> skip ;
BLOCK_COMMENT : '/*' .*? '*/' -> skip ;