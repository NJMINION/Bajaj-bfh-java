import sys
from pathlib import Path

try:
	from pypdf import PdfReader
except Exception as exc:
	print("Missing dependency pypdf. Install with: pip install pypdf", file=sys.stderr)
	raise


def extract_text_from_pdf(pdf_path: Path) -> str:
	reader = PdfReader(str(pdf_path))
	text_parts = []
	for page in reader.pages:
		page_text = page.extract_text() or ""
		text_parts.append(page_text)
	return "\n\n".join(text_parts).strip()


def main() -> None:
	if len(sys.argv) < 3:
		print("Usage: python extract_pdf_text.py <input.pdf> <output.txt>", file=sys.stderr)
		sys.exit(2)
	input_pdf = Path(sys.argv[1])
	output_txt = Path(sys.argv[2])

	if not input_pdf.exists():
		print(f"Input PDF not found: {input_pdf}", file=sys.stderr)
		sys.exit(1)

	text = extract_text_from_pdf(input_pdf)
	output_txt.write_text(text, encoding="utf-8")
	print(f"Wrote text to {output_txt}")


if __name__ == "__main__":
	main()


