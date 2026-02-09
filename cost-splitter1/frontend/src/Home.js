import React, { Component } from 'react';
import './App.css';
import AppNavbar from './AppNavbar';
import { Link } from 'react-router-dom';
import { Button, Container, Table } from 'reactstrap';

class Home extends Component {
    render() {
        return (
            <div>
                <AppNavbar/>
                <Container fluid>
                    <h1 className="center-text">Cost Splitter</h1>
                    <Button className="button-spacing transparent01"><Link to="/groups">Відкрити список груп</Link></Button>
                    <Table borderless={true} >
                        <tbody >
                            <tr>
                                <td className="image-cell1 image-size transparent01" width="50%">
                                </td>
                                <td className="transparent01" width="50%">
                                <h4>Відстежуйте баланс</h4>
                                Слідкуйте за спільними витратами, залишками та хто кому винен.
                                </td>
                            </tr>
                            <tr>
                                <td className="transparent">
                                <h4>Організуйте витрати</h4>
                                Розділіть витрати в будь-якій групі: поїздки, сусіди, друзі та родина.</td>
                                <td className="transparent image-cell2">
                                </td>
                            </tr>
                            <tr>
                                <td className="image-cell3 image-size transparent01">
                                </td>
                                <td className="transparent01"><h4>Легко додавайте витрати</h4>
                                Швидко додавайте витрати на ходу, поки не забули, хто заплатив.</td>
                            </tr>
                        </tbody>
                    </Table>
                </Container>
            </div>
        );
    }
}

export default Home;