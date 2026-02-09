import React, { Component } from 'react';
import { Link, withRouter } from 'react-router-dom';
import { Button, Container, Form, FormGroup, Input, Label } from 'reactstrap';
import AppNavbar from './AppNavbar';

class GroupEdit extends Component {

    emptyItem = {
        name: '',
        currency: '',
        users: [{ username: '', email: '' }]
    };

    constructor(props) {
        super(props);
        this.state = {
            item: this.emptyItem,
            errors: {}
        };
        this.handleChange = this.handleChange.bind(this);
        this.handleUserChange = this.handleUserChange.bind(this);
        this.handleAddUser = this.handleAddUser.bind(this);
        this.handleRemoveUser = this.handleRemoveUser.bind(this);
        this.handleSubmit = this.handleSubmit.bind(this);
    }

    async componentDidMount() {
        if (this.props.match.params.id !== 'new') {
            const group = await (await fetch(`/groups/${this.props.match.params.id}`)).json();
            this.setState({ item: group });
        }
    }

    handleChange(event) {
        const target = event.target;
        const value = target.value;
        const name = target.name;
        let item = { ...this.state.item };
        item[name] = value;
        this.setState({ item });
    }

    handleUserChange(index, event) {
        const target = event.target;
        const value = target.value;
        const name = target.name;
        let item = { ...this.state.item };
        item.users[index][name] = value;
        this.setState({ item });
    }

    handleAddUser() {
        let item = { ...this.state.item };
        if (item.users.length < 10) {
            item.users.push({ username: '', email: '' });
            this.setState({ item });
        }
    }

    handleRemoveUser(index) {
        let item = { ...this.state.item };
        item.users.splice(index, 1);
        this.setState({ item });
    }

    validate() {
        const { item } = this.state;
        let errors = {};
        if (!item.name) errors.name = 'Name is required.';
        if (!item.currency) errors.currency = 'Currency is required.';
        this.setState({ errors });
        return Object.keys(errors).length === 0;
    }

    async handleSubmit(event) {
        event.preventDefault();
        if (!this.validate()) return;

        const { item } = this.state;

        await fetch('/groups' + (item.id ? '/' + item.id : ''), {
            method: (item.id) ? 'PUT' : 'POST',
            headers: {
                'Accept': 'application/json',
                'Content-Type': 'application/json'
            },
            body: JSON.stringify(item),
        });
        this.props.history.push('/groups');
    }

    render() {
        const { item, errors } = this.state;
        const title = <h2>{item.id ? 'Редагувати групу' : 'Створити групу'}</h2>;

        return (
            <div>
                <AppNavbar />
                <Container>
                    {title}
                    <Form onSubmit={this.handleSubmit}>
                        <FormGroup>
                            <Label for="name">Назва</Label>
                            <Input type="text" name="name" id="name" value={item.name || ''}
                                onChange={this.handleChange} autoComplete="name" />
                            {errors.name && <div className="text-danger">{errors.name}</div>}
                        </FormGroup>
                        <FormGroup>
                            <Label for="currency">Валюта</Label>
                            <Input type="text" name="currency" id="currency" value={item.currency || ''}
                                onChange={this.handleChange} autoComplete="currency" />
                            {errors.currency && <div className="text-danger">{errors.currency}</div>}
                        </FormGroup>
                        <Label for="users">Користувачі:</Label>
                        {item.users.map((user, index) => (
                            <div className="container" key={index}>
                                <FormGroup>
                                    <Label for={`username-${index}`}>Імʼя</Label>
                                    <Input type="text" name="username" id={`username-${index}`} value={user.username || ''}
                                        onChange={(e) => this.handleUserChange(index, e)} autoComplete="username" />
                                </FormGroup>
                                <FormGroup>
                                    <Label for={`email-${index}`}>Імейл</Label>
                                    <Input type="email" name="email" id={`email-${index}`} value={user.email || ''}
                                        onChange={(e) => this.handleUserChange(index, e)} autoComplete="email" />
                                </FormGroup>
                                <Button color="warning" className="button-top-spacing" onClick={() => this.handleRemoveUser(index)}>Видалити користувача</Button>
                            </div>
                        ))}
                        <Button color="primary" className="button-top-spacing" onClick={this.handleAddUser}>Додати користувача</Button>
                        <FormGroup>
                            <Button color="primary" className="button-top-spacing" type="submit">Зберегти</Button>{' '}
                            <Button color="secondary" className="button-top-spacing" tag={Link} to="/groups">Відміна</Button>
                        </FormGroup>
                    </Form>
                </Container>
            </div>
        );
    }
}

export default withRouter(GroupEdit);