from io import StringIO

from grammarinator.runtime.rule import Rule

LINE_DELIMITERS = {';', '{'}
NOSPACE = {':', '+', '-', '*', '/', '%', '(',}

def pelisky_serializer(root: Rule) -> str:
	indent: int = 0
	res: str = ""
	newlined = False
	with StringIO() as s:
		for token in root.tokens():
			if (token[-1] in LINE_DELIMITERS):
				_ = s.write(f"{token} \n")
				newlined = True
				if (token[-1] == "{"):
					indent += 1
			else:
				if token[-1] == "}":
					indent -= 1
				_ = s.write(f"{('\t'*indent) if newlined else ""}{token}{"" if token[-1] in NOSPACE else " "}{'\n' if token[-1] == "}" else ""}")
				if token[-1] != "}":
					newlined = False
				
		res = s.getvalue()
	return res
