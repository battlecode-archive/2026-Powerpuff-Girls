import sys
import os
import json
from jinja2 import Environment, FileSystemLoader

def main():
    if len(sys.argv) < 3:
        print("Usage:")
        print("  python gen.py <template_path> <output_path> [data.json]")
        sys.exit(1)

    # Paths given relative to this script's location
    script_dir = os.path.dirname(os.path.abspath(__file__))

    template_path = os.path.join(script_dir, sys.argv[1])
    output_path   = os.path.join(script_dir, sys.argv[2])

    data = {}

    # Optional JSON data file
    if len(sys.argv) >= 4:
        data_path = os.path.join(script_dir, sys.argv[3])
        with open(data_path, "r") as f:
            data = json.load(f)

    # Split template directory + filename
    template_dir, template_file = os.path.split(template_path)

    # Create Jinja environment
    env = Environment(
        loader=FileSystemLoader(template_dir),
        autoescape=False,
        trim_blocks=True,
        lstrip_blocks=True
    )

    # Load template
    template = env.get_template(template_file)

    # Render
    code = template.render(**data)

    # Ensure output directory exists
    os.makedirs(os.path.dirname(output_path), exist_ok=True)

    # Write output
    with open(output_path, "w") as f:
        f.write(code)

    print(f"Generated: {output_path}")

if __name__ == "__main__":
    main()
