import argparse
import xml.etree.ElementTree as ET
from utils.global_count import GlobalCount
import jinja2

def create_config_node():
    new_node = ET.Element('node', attrib={
        'name': "config",
        'model': "minecraft_config",
        'ignore_questions': "true",
        'min_match_score': "strict matching"
    })

    attributes = [
        {'name': "x position", 'value': "714"},
        {'name': "y position", 'value': "156"},
        {'name': "threshold", 'value': "0.0"},
        {'name': "icon name", 'value': "fixed_comm"},
        {'name': "doc file", 'value': ""},
        {'name': "tooltip", 'value': ""},
        {'name': "creation source", 'value': "Object Palette"},
        {'name': "creation timestamp", 'value': "19:29:22 Apr 14 2024"},
        {'name': "creation data", 'value': ""},
        {'name': "label color", 'value': "black"}
    ]

    for attr in attributes:
        ET.SubElement(new_node, 'attr', attrib=attr)
    
    return new_node


if __name__ == '__main__':
    argparser = argparse.ArgumentParser()
    argparser.add_argument('--filename', '-f', type=str)
    argparser.add_argument('--output', '-o', type=str)
    argparser.add_argument('--app_json_path', '-j', type=str, default='')

    args = argparser.parse_args()

    # read xml file
    tree = ET.parse(args.filename)
    root = tree.getroot().find('subnet')
    root.append(create_config_node())

    # global_count
    node_et = root.findall('node')
    link_et = root.findall('link')
    GlobalCount.init(node_et, link_et)

    # print('node_count:', GlobalCount.get_node_count())
    # print('link_count:', GlobalCount.get_link_count())

    # jinja2
    env = jinja2.Environment(loader=jinja2.FileSystemLoader('./'))
    template = env.get_template('templates/ema_template.em.c.j2')

    # render
    output = template.render(
        prg_count = GlobalCount.get_prg_count(),
        obj_count = GlobalCount.get_obj_count(),
        OBJ_ATTR_PROS_id = GlobalCount.OBJ_ATTR_PROS_id,
        opnet_node_list = GlobalCount.opnet_node_list,
        opnet_link_list = GlobalCount.opnet_link_list,
        app_json_path = args.app_json_path.replace('\\', '/'),
        ema_model_name = args.output
    )
    with open(f'{args.output}.em.c', 'w+') as f:
        f.write(output)
    


