import React, { Component } from 'react';
import { Button, ButtonGroup, Container, Table } from 'reactstrap';
import AppNavbar from './AppNavbar';
import { Link } from 'react-router-dom';

class GroupList extends Component {

    constructor(props) {
        super(props);
        this.state = { groups: [] };
        this.remove = this.remove.bind(this);
    }

    componentDidMount() {
        fetch('/groups')
            .then(response => response.json())
            .then(data => this.setState({ groups: data }));
    }

    async remove(id) {
        await fetch(`/groups/${id}`, {
            method: 'DELETE',
            headers: {
                'Accept': 'application/json',
                'Content-Type': 'application/json'
            }
        }).then(() => {
            let updatedGroups = [...this.state.groups].filter(i => i.id !== id);
            this.setState({ groups: updatedGroups });
        });
    }

    handleClickView(id) {
      this.props.history.push(`/groupsOverview/${id}`);
    }

    render() {
        const { groups } = this.state;

        const groupList = groups.map(group => {
            return <tr className="transparent" key={group.id}>
                <td className="transparent" style={{ whiteSpace: 'nowrap' }}>{group.name}</td>
                <td className="transparent">{group.currency}</td>
                <td className="transparent">{group.users.length}</td>
                <td className="transparent">{new Date(group.createdAt).toLocaleString()}</td>
                <td className="transparent">
                    <ButtonGroup>
                        <Button size="sm" color="info" onClick={() => this.handleClickView(group.id)}>Перегляд</Button>
                        <Button size="sm" color="primary" tag={Link} to={"/groups/" + group.id}>Редагувати</Button>
                        <Button size="sm" color="danger" onClick={() => this.remove(group.id)}>Видалити</Button>
                    </ButtonGroup>
                </td>
            </tr>
        });

        return (
            <div>
                <AppNavbar />
                <Container fluid>
                    <div className="float-right">
                        <Button color="success" tag={Link} to="/groups/new">Створити групу</Button>
                    </div>
                    <h3>Групи</h3>
                    <Table className="mt-4">
                        <thead>
                            <tr>
                                <th width="20%" className="transparent01">Назва</th>
                                <th width="20%" className="transparent01">Валюта</th>
                                <th width="20%" className="transparent01">Кількість людей</th>
                                <th width="20%" className="transparent01">Створена</th>
                                <th width="20%" className="transparent01">Дії</th>
                            </tr>
                        </thead>
                        <tbody>
                            {groupList}
                        </tbody>
                    </Table>
                </Container>
            </div>
        );
    }
}

export default GroupList;
